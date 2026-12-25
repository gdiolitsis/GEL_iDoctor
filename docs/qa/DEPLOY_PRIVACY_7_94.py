#!/usr/bin/env python3
"""Change only existing GEL iDoctor live Hosting privacy page.

No app rebuild, Functions/rules/database changes, IAM changes, Play upload, or new
site. Run in authorized Google Cloud Shell. Dry-run unless --apply provided.
https://firebase.google.com/docs/hosting/api-deploy
"""
import argparse
import gzip
import hashlib
import json
import re
import subprocess
import sys
import time
from urllib.parse import urlencode, urlsplit
from urllib.request import Request, build_opener, HTTPRedirectHandler, urlopen
from urllib.error import HTTPError

SITE = 'sites/gel-idoctor'
LIVE = SITE + '/channels/live'
API = 'https://firebasehosting.googleapis.com/v1beta1/'
PUBLIC = 'https://gel-idoctor.web.app/privacy'
POLICY = ('https://raw.githubusercontent.com/gdiolitsis/GEL_iDoctor/'
          'd68ebb1aeb5cb238ad44210a4e1712b43e2c7dfb/hosting/privacy/index.html')
GIT_BLOB = 'dfebb342a7909b298f9401efd28190f62a5a6026'
EXPECTED_LIVE_VERSION = 'sites/gel-idoctor/versions/bd4fba9c156bb999'
PATH_CHOICES = ('/privacy/index.html', '/privacy.html', '/privacy')
H = re.compile(r'^[a-f0-9]{64}$')
VERSION_PREFIX = SITE + '/versions/'

def require(ok, message):
    if not ok:
        raise RuntimeError(message)

class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        raise RuntimeError('Unexpected redirect from Firebase API; stopped.')

def fetch_public(url):
    r = Request(url, headers={'Cache-Control': 'no-cache', 'User-Agent': 'GEL-iDoctor-privacy-verification'})
    with urlopen(r, timeout=30) as f:
        require(urlsplit(f.geturl()).hostname == urlsplit(url).hostname, 'Unexpected public URL redirect')
        return f.read(1024 * 1024)

def verify_policy(blob):
    require(hashlib.sha1(b'blob ' + str(len(blob)).encode() + b'\x00' + blob).hexdigest() == GIT_BLOB,
            'Pinned policy Git blob does not match')
    for s in (b'Last updated: December 25, 2026', b'id="account-deletion"', b'remote diagnostic service sessions',
              b'public GEL iDoctor 7.0 release'):
        require(s in blob, 'Policy content validation failed')
    return blob

class Hosting:
    def __init__(self, token):
        self.token = token
        self.opener = build_opener(NoRedirect())
    def request(self, method, path, body=None, raw=None):
        url = path if path.startswith('https://') else API + path
        host = urlsplit(url)
        require(host.scheme == 'https' and host.hostname in
                ('firebasehosting.googleapis.com','upload-firebasehosting.googleapis.com') and not host.username,
                'Unexpected Firebase API URL')
        headers = {'Authorization': 'Bearer ' + self.token}
        data = None
        if body is not None:
            data = json.dumps(body).encode()
            headers['Content-Type'] = 'application/json'
        if raw is not None:
            data = raw
            headers['Content-Type'] = 'application/octet-stream'
        try:
            with self.opener.open(Request(url, data=data, headers=headers, method=method), timeout=90) as r:
                response = r.read(8 * 1024 * 1024)
        except HTTPError as e:
            # Print status only, never auth headers or credentials.
            raise RuntimeError(f'Firebase {method} returned HTTP {e.code}; stopped. Inspect the console before retrying.') from None
        return json.loads(response) if response.strip() and response.lstrip().startswith(b'{') else {}
    def current(self):
        r = self.request('GET', LIVE + '/releases?pageSize=1').get('releases', [])
        require(len(r) == 1, 'Unable to identify a unique live release')
        v = r[0].get('version', {}).get('name','')
        require(v.startswith(VERSION_PREFIX), 'Wrong site or missing live version')
        return v
    def version(self, version):
        require(version.startswith(VERSION_PREFIX), 'Wrong version site')
        return self.request('GET', version)
    def files(self, version):
        result, token = {}, None
        seen = set()
        for _ in range(100):
            args = {'pageSize':1000,'status':'ACTIVE'}
            if token: args['pageToken']=token
            data=self.request('GET',version+'/files?'+urlencode(args))
            for f in data.get('files', []):
                path, h = f.get('path'), f.get('hash')
                require(isinstance(path,str) and path.startswith('/') and path not in result and
                        isinstance(h,str) and H.fullmatch(h) and f.get('status')=='ACTIVE',
                        'Unexpected/duplicate file record or incomplete upload')
                result[path]=h
            token=data.get('nextPageToken')
            if not token: return result
            require(token not in seen,'Pagination repeated')
            seen.add(token)
        raise RuntimeError('Too many pages; stopped before modifying site.')

def plan(files, policy):
    matches = set(files) & set(PATH_CHOICES)
    require(len(matches)==1,'Expected exactly one existing privacy asset; no change made.')
    path = matches.pop()
    compressed = gzip.compress(policy, mtime=0)
    digest = hashlib.sha256(compressed).hexdigest()
    desired = dict(files)
    desired[path] = digest
    require(set(desired)==set(files), 'File paths changed')
    require(all(desired[k]==files[k] for k in files if k!=path), 'Non-privacy file hash changed')
    return path, compressed, digest, desired

def deploy(api, policy, live_bytes, apply):
    old=api.current()
    if live_bytes == policy:
        print('ALREADY_CURRENT: live privacy is exact approved policy. No changes.')
        return
    require(old == EXPECTED_LIVE_VERSION,
            'Live release changed since console review; stopped before writes.')
    require(b'GEL iDoctor' in live_bytes and b'November 5, 2026' in live_bytes,
            'Live privacy differs from reviewed baseline; stopped.')
    v=api.version(old)
    require(v.get('status') == 'FINALIZED', 'Live version not finalized')
    require('config' in v and isinstance(v['config'],dict),'Missing existing hosting config')
    config=v['config']
    files=api.files(old)
    require(len(files)>=2,'Existing file inventory incomplete; stopped')
    path,data,h,desired=plan(files,policy)
    print(f'CHECKED: {len(files)} current assets. Only {path} will change; config preserved.')
    if not apply:
        print('DRY_RUN_OK: no writes')
        return
    require(api.current()==old,'Concurrent live update: stopped')
    candidate=api.request('POST',SITE+'/versions',{'config':config})
    new=candidate.get('name','')
    require(new.startswith(VERSION_PREFIX) and new!=old and candidate.get('status')=='CREATED',
            'Unexpected candidate, not releasing')
    out=api.request('POST',new+':populateFiles',{'files':desired})
    hashes=out.get('uploadRequiredHashes',[])
    require(set(hashes)<= {h}, 'A preserved asset was not available; not releasing')
    if h in hashes:
        expected='https://upload-firebasehosting.googleapis.com/upload/'+new+'/files'
        require(out.get('uploadUrl')==expected,'Unexpected upload URL; not releasing')
        api.request('POST',expected+'/'+h,raw=data)
    api.request('PATCH',new+'?updateMask=status',{'status':'FINALIZED'})
    actual=api.version(new)
    require(actual.get('status')=='FINALIZED' and actual.get('config')==config,
            'Final version config mismatch; not releasing')
    require(api.files(new)==desired, 'Final file inventory mismatch; not releasing')
    require(api.current()==old,'Concurrent live release changed; not releasing')
    api.request('POST',LIVE+'/releases?'+urlencode({'versionName':new}),{
        'message':'GEL iDoctor 7.0 privacy disclosure only; all other live files retained'})
    require(api.current()==new,'Release result not verified; check console; do not retry')
    print('HOSTING_RELEASED:',new)
    # No repeated write; only check public content a few times for propagation.
    for _ in range(6):
        if fetch_public(PUBLIC)==policy:
            print('PRIVACY_OK: https://gel-idoctor.web.app/privacy#account-deletion')
            print('OTHER_HOSTING_FILES_AND_CONFIG_PRESERVED')
            return
        time.sleep(5)
    print('Release exists, but live bytes not verified yet; do not redeploy.')
    raise RuntimeError('Public cache/verification pending; inspect live page.')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply',action='store_true',help='Release validated privacy-only change')
    opts=parser.parse_args()
    account=subprocess.check_output(['gcloud','config','get-value','account'],text=True,stderr=subprocess.DEVNULL).strip()
    require(account and account != '(unset)','Cloud Shell must use an authorized Google account.')
    policy=verify_policy(fetch_public(POLICY))
    live=fetch_public(PUBLIC)
    token=subprocess.check_output(['gcloud','auth','print-access-token'],text=True,stderr=subprocess.DEVNULL).strip()
    require(token,'No Google access token')
    deploy(Hosting(token),policy,live,opts.apply)

if __name__=='__main__':
    try: main()
    except Exception as e:
        print('STOP:',str(e),file=sys.stderr)
        sys.exit(1)
