package com.gel.cleaner;

/**
 * One human-readable conclusion for every Lab 14A evidence branch.
 * Never equates experimental voltage response with measured SoH, battery
 * life in hours, a confirmed physical defect, or mandatory replacement.
 */
public final class Lab14HumanVerdict {
    private Lab14HumanVerdict() {}

    public enum Tone { POSITIVE, CAUTION, NEUTRAL }

    public static final class Decision {
        public final Tone tone;
        public final String message;
        private Decision(Tone tone, String message) {
            this.tone = tone;
            this.message = message;
        }
    }

    private static Decision result(Tone tone, boolean greek, String el, String en) {
        return new Decision(tone, greek ? el : en);
    }

    public static Decision evaluate(
            boolean greek,
            String stressClass,
            boolean fullValidRun,
            boolean systemLimited,
            boolean voltageDropFlag,
            boolean voltageReturnedNearBaseline,
            boolean gaugeDiscrepancyFlag,
            boolean electricalBehaviourFlag,
            float thermalRiseC,
            float batteryPeakC
    ) {
        // A temperature reading can be important even when the stress run
        // itself did not provide enough electrical evidence.
        if (Float.isFinite(batteryPeakC) && batteryPeakC >= 50f) {
            return result(Tone.CAUTION, greek,
                    "Η μπαταρία έφτασε σε πολύ υψηλή θερμοκρασία. Σταμάτησε την καταπόνηση και άφησε τη συσκευή να κρυώσει. Μην επαναλάβεις τώρα το τεστ, ακόμη κι αν κάνεις επανεκκίνηση: μπορεί να την επιβαρύνεις ξανά. Αν η υψηλή θερμοκρασία επιμένει, αν υπάρξει διόγκωση ή ασυνήθιστη οσμή, σταμάτησε τη χρήση και ζήτησε τεχνικό έλεγχο. Η θερμοκρασία μόνη της δεν αποδεικνύει ότι πρέπει να αλλαχτεί η μπαταρία.",
                    "The battery reached a very high temperature. Stop the stress test and let the device cool. Do not immediately rerun it, even after restarting the phone, as this could stress it again. If unusual heat persists, or you notice swelling or an unusual smell, stop use and seek technical assessment. High temperature alone does not prove that the battery needs replacement.");
        }
        if (Float.isFinite(batteryPeakC) && batteryPeakC >= 45f) {
            return result(Tone.CAUTION, greek,
                    "Η μπαταρία ζεστάθηκε περισσότερο από το συνηθισμένο κατά την καταπόνηση. Άφησε τη συσκευή να κρυώσει. Μπορεί να συνέβαλαν οι απαιτητικές εργασίες ή ένα ζεστό περιβάλλον — η δοκιμή δεν μπορεί να ξεχωρίσει την αιτία. Αν ζεσταίνεται ασυνήθιστα και σε ελαφριά καθημερινή χρήση, χωρίς ζεστό περιβάλλον, ζήτησε τεχνικό έλεγχο. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή τη μέτρηση.",
                    "The battery became warmer than usual during stress. Let the phone cool. Heavy tasks or a warm environment may have contributed; this test cannot establish the cause. If it gets unusually hot during light everyday use in a normal environment, seek technical assessment. No repeat stress test is needed for this reading alone.");
        }

        if (systemLimited) {
            return result(Tone.NEUTRAL, greek,
                    "Το κινητό μείωσε αυτόματα την καταπόνηση για να προστατεύσει τη λειτουργία του. Έτσι δεν έχουμε αρκετά στοιχεία για να κρίνουμε την μπαταρία. Αυτό δεν σημαίνει ότι είναι χαλασμένη ή ότι πρέπει να αλλαχτεί. Δεν χρειάζεται να επαναλάβεις αμέσως τη δοκιμή· αν έχεις προβλήματα στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο.",
                    "The phone automatically limited the workload, so this test cannot assess the battery reliably. That does not mean the battery is broken or needs replacing. You do not need to rerun it immediately; seek assessment if you have problems in everyday use.");
        }
        boolean knownClass = "Weak".equals(stressClass)
                || "Critical".equals(stressClass)
                || "Normal".equals(stressClass)
                || "Good".equals(stressClass)
                || "Excellent".equals(stressClass);
        if (!fullValidRun || !knownClass) {
            return result(Tone.NEUTRAL, greek,
                    "Δυστυχώς δεν κατάφερα να πάρω τις αξιόπιστες μετρήσεις που χρειάζομαι. Αυτό μπορεί να οφείλεται στο λογισμικό της συσκευής ή στους περιορισμούς πρόσβασης του Android. Δεν μπορώ να εκφέρω γνώμη για την κατάστασή της. Αν έχεις προβλήματα στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο· μην θεωρήσεις ότι η έλλειψη αποτελέσματος σημαίνει βλάβη.",
                    "Unfortunately, I could not obtain the reliable readings needed to assess your battery. This may be due to the device software or Android access restrictions. I cannot give a reliable opinion about its condition. Seek technical assessment if you experience problems during normal use; missing data does not prove a fault.");
        }

        if (voltageDropFlag || electricalBehaviourFlag) {
            return result(Tone.CAUTION, greek,
                    "Παρατήρησα ηλεκτρική αστάθεια κατά την καταπόνηση. Αυτό δεν αποδεικνύει ότι η μπαταρία χρειάζεται αντικατάσταση. Αν το κινητό παρουσιάζει προβλήματα στην καθημερινή χρήση, όπως ξαφνικά σβησίματα ή αστάθεια, ζήτησε τεχνικό έλεγχο για να διαπιστωθεί η αιτία και αν χρειάζεται αλλαγή μπαταρίας. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή την ένδειξη.",
                    "The stress test recorded electrical instability. This alone does not prove the battery needs replacing. If you have unexpected shutdowns or instability in everyday use, seek a technician's assessment to establish the cause and whether replacement is appropriate. A second stress test is not required for this reading alone.");
        }
        if (gaugeDiscrepancyFlag) {
            return result(Tone.CAUTION, greek,
                    "Η ένδειξη φόρτισης της μπαταρίας δεν ήταν απόλυτα συνεπής στη δοκιμή. Αν δεν σου δημιουργεί προβλήματα στην καθημερινή χρήση, μπορείς να αγνοήσεις αυτή την αστάθεια των μετρήσεων. Αν το ποσοστό πέφτει απότομα ή το κινητό σβήνει απρόσμενα, ζήτησε τεχνικό έλεγχο. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή την ένδειξη.",
                    "The battery charge indicator was not fully consistent during this test. If it causes no problems in everyday use, you can disregard this measurement variation. Seek technical assessment if the percentage jumps suddenly or the phone unexpectedly shuts down. This finding alone does not require another stress test.");
        }
        if ("Critical".equals(stressClass)) {
            if (voltageReturnedNearBaseline) {
                return result(Tone.CAUTION, greek,
                        "Βρήκαμε μεγάλη πτώση τάσης στην καταπόνηση, αλλά μετά το φορτίο η τάση επέστρεψε κοντά στην αρχική της τιμή. Αυτή είναι θετική ένδειξη ανάκαμψης, όχι απόδειξη ότι η μπαταρία είναι σαν καινούργια. Μπορείς να συνεχίσεις τη χρήση αν δεν παρουσιάζει προβλήματα. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτό· αν εμφανίζονται ξαφνικά σβησίματα ή αστάθεια, ζήτησε τεχνικό έλεγχο.",
                        "Voltage dropped significantly under load but returned close to its initial reading afterwards. This is a positive recovery sign, not proof the battery is like new. You may continue using it if there are no problems. Another stress test is not needed for this alone; seek assessment if shutdowns or instability occur.");
            }
            return result(Tone.CAUTION, greek,
                    "Βρήκαμε μεγάλη πτώση τάσης στην καταπόνηση. Δεν έχουμε επιβεβαιώσει επαρκή επαναφορά προς την αρχική τιμή, γι' αυτό δεν μπορώ να πω ότι αντέδρασε φυσιολογικά. Η ένδειξη μόνη της δεν σημαίνει υποχρεωτική αλλαγή μπαταρίας, ούτε χρειάζεται να επαναλάβεις την καταπόνηση. Αν αντιμετωπίζεις ξαφνικά σβησίματα, αστάθεια ή μεγάλη πτώση αυτονομίας, ζήτησε τεχνικό έλεγχο και συζήτησε το ενδεχόμενο αντικατάστασης.",
                    "Voltage dropped significantly under stress, without confirmed recovery close to its initial level. I cannot call this a normal response. This alone does not mandate battery replacement or another stress test. If you experience shutdowns, instability or markedly reduced battery life, seek technical assessment and consider whether replacement is appropriate.");
        }
        if (Float.isFinite(thermalRiseC) && thermalRiseC >= 6.5f) {
            return result(Tone.CAUTION, greek,
                    "Η θερμοκρασία της μπαταρίας ανέβηκε αισθητά στη δοκιμή, χωρίς όμως να φτάσει σε υψηλή απόλυτη θερμοκρασία. Αυτή η μεταβολή από μόνη της δεν σημαίνει ότι υπάρχει βλάβη ή ότι χρειάζεται αντικατάσταση. Δεν χρειάζεται να ξανακάνεις καταπόνηση μόνο γι' αυτό. Αν παρατηρείς ασυνήθιστη ζέστη στην κανονική χρήση, ζήτησε τεχνικό έλεγχο.",
                    "Battery temperature rose noticeably during stress, but the absolute temperature was not high. The rise alone does not establish a fault or need for replacement. No repeat stress test is needed for this alone. Seek assessment if the phone gets unusually hot during normal use.");
        }
        if (!Float.isFinite(thermalRiseC) || thermalRiseC < -2f || thermalRiseC > 20f) {
            return result(Tone.NEUTRAL, greek,
                    "Πήραμε ηλεκτρικές μετρήσεις, αλλά δεν έχουμε αξιόπιστη εικόνα της αλλαγής θερμοκρασίας. Γι' αυτό δεν δίνουμε συνολική αξιολόγηση. Δεν σημαίνει ότι χρειάζεται αλλαγή μπαταρίας. Η επανάληψη είναι προαιρετική, όχι απαραίτητη· αν υπάρχει πρόβλημα στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο.",
                    "We recorded electrical readings, but the temperature change could not be assessed reliably, so we cannot give an overall assessment. This does not mean the battery needs replacing. Retesting is optional, not required; seek assessment if you have everyday-use problems.");
        }
        if ("Weak".equals(stressClass)) {
            return result(Tone.CAUTION, greek,
                    "Φίλε, η μπαταρία σου δείχνει σημάδια φυσιολογικής φθοράς, αλλά ανταποκρίθηκε ικανοποιητικά σε αυτή τη δοκιμή χωρίς άλλες ανησυχητικές ενδείξεις. Με τον χρόνο μπορεί να έχει μειωθεί η αυτονομία της — το 14Α δεν μετρά πόσες ώρες έχασε. Αν εξακολουθεί να σε εξυπηρετεί, μπορείς να την κρατήσεις χωρίς να επαναλάβεις το τεστ. Αν θέλεις μεγαλύτερη αυτονομία, μπορείς να επιλέξεις αντικατάσταση. Δεν μπορούμε όμως να υποσχεθούμε ότι δεν θα παρουσιάσει ποτέ άλλο πρόβλημα.",
                    "Your battery shows signs consistent with normal wear but responded satisfactorily in this test, without other concerning readings. Battery life may decrease over time; Lab 14A does not measure the hours lost. If it still meets your needs, you can keep using it without repeating the test. Replacement is an option if you want longer battery life. No test can promise that future problems will never occur.");
        }
        return result(Tone.POSITIVE, greek,
                "Η μπαταρία σου ανταποκρίθηκε πολύ καλά στην καταπόνηση και οι μετρήσεις της συγκεκριμένης δοκιμής είναι φυσιολογικές. Δεν χρειάζεται κάποια ενέργεια ή δεύτερος έλεγχος από αυτό το αποτέλεσμα. Αυτό δεν πιστοποιεί ότι η μπαταρία είναι σαν καινούργια ή ότι δεν θα παρουσιάσει ποτέ πρόβλημα.",
                "Your battery responded very well under stress, with normal readings in this test. No action or second test is needed based on these results. This does not certify that the battery is like new or that future problems are impossible.");
    }
}
