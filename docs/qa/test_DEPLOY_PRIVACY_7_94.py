import importlib.util
import unittest
from unittest.mock import patch
spec=importlib.util.spec_from_file_location('d',str(__import__('pathlib').Path(__file__).with_name('DEPLOY_PRIVACY_7_94.py')))
d=importlib.util.module_from_spec(spec);spec.loader.exec_module(d)
OLD=d.VERSION_PREFIX+'6bb999abcd'
NEW=d.VERSION_PREFIX+'987654abcd'
POLICY=b'New exact approved content'
BASELINE=b'GEL iDoctor November 5, 2026'
FILES={'/privacy/index.html':'a'*64, '/connect/index.html':'b'*64,'/.well-known/assetlinks.json':'c'*64}
CONFIG={'cleanUrls':True}

class Fake:
    def __init__(self, change=False, mismatch=False, missing=False):
        self.live=OLD;self.current_calls=0;self.events=[];self.newfiles={};self.change=change;self.mismatch=mismatch;self.missing=missing
    def current(self):
        self.current_calls+=1
        if self.change and self.current_calls>=3:self.live=d.VERSION_PREFIX+'concurrent'
        return self.live
    def version(self,v):
        return {'status':'FINALIZED','config':({'cleanUrls':False} if self.mismatch and v==NEW else CONFIG)}
    def files(self,v):
        return FILES if v==OLD else self.newfiles
    def request(self,m,p,body=None,raw=None):
        self.events.append((m,p))
        if p==d.SITE+'/versions':return {'name':NEW,'status':'CREATED'}
        if p==NEW+':populateFiles':
            self.newfiles=body['files'];h=self.newfiles['/privacy/index.html']
            return {'uploadRequiredHashes':['b'*64] if self.missing else [h],
                    'uploadUrl':'https://upload-firebasehosting.googleapis.com/upload/'+NEW+'/files'}
        if 'releases?' in p:
            self.live=NEW
        return {}

class Tests(unittest.TestCase):
    def test_exact_change_only(self):
        p,data,h,out=d.plan(FILES,POLICY)
        self.assertEqual(p,'/privacy/index.html')
        self.assertEqual(out['/connect/index.html'],FILES['/connect/index.html'])
        self.assertEqual(out['/.well-known/assetlinks.json'],FILES['/.well-known/assetlinks.json'])
        self.assertEqual(set(out),set(FILES))
    def test_no_write_dry_run(self):
        f=Fake();d.deploy(f,POLICY,BASELINE,False);self.assertEqual(f.events,[])
    def test_release_with_verified_preservation(self):
        f=Fake()
        with patch.object(d,'fetch_public',return_value=POLICY):d.deploy(f,POLICY,BASELINE,True)
        self.assertEqual(f.live,NEW)
        self.assertEqual(sum('releases?' in p for _,p in f.events),1)
    def test_concurrent_live_change_prevents_release(self):
        f=Fake(change=True)
        with self.assertRaises(RuntimeError):d.deploy(f,POLICY,BASELINE,True)
        self.assertFalse(any('releases?' in p for _,p in f.events))
    def test_config_mismatch_prevents_release(self):
        f=Fake(mismatch=True)
        with self.assertRaises(RuntimeError):d.deploy(f,POLICY,BASELINE,True)
        self.assertFalse(any('releases?' in p for _,p in f.events))
    def test_missing_old_file_requires_abort(self):
        f=Fake(missing=True)
        with self.assertRaises(RuntimeError):d.deploy(f,POLICY,BASELINE,True)
        self.assertFalse(any('releases?' in p for _,p in f.events))
    def test_already_live_no_write(self):
        f=Fake();d.deploy(f,POLICY,POLICY,True);self.assertEqual(f.events,[])
    def test_wrong_path_prevents_release(self):
        with self.assertRaises(RuntimeError):d.plan({'/foo':'a'*64},POLICY)
if __name__=='__main__':unittest.main()
