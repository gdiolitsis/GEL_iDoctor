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
                    "Η μπαταρία έφτασε σε πολύ υψηλή θερμοκρασία. Σταμάτησε την καταπόνηση και άφησε τη συσκευή να κρυώσει. Μην επαναλάβεις τώρα το τεστ, ακόμη κι αν κάνεις επανεκκίνηση: μπορεί να την επιβαρύνεις ξανά. Αν η υψηλή θερμοκρασία επιμένει στην κανονική χρήση, σταμάτησε τη χρήση και ζήτησε τεχνικό έλεγχο. Η θερμοκρασία μόνη της δεν αποδεικνύει ότι πρέπει να αλλαχτεί η μπαταρία.",
                    "The battery reached a very high temperature. Stop the stress test and let the device cool. Do not immediately rerun it, even after restarting the phone, as this could stress it again. If unusual heat persists during normal use, stop use and seek technical assessment. High temperature alone does not prove that the battery needs replacement.");
        }
        if (Float.isFinite(batteryPeakC) && batteryPeakC >= 45f) {
            return result(Tone.CAUTION, greek,
                    "Η μπαταρία ζεστάθηκε περισσότερο από το συνηθισμένο κατά την καταπόνηση. Άφησε τη συσκευή να κρυώσει. Μπορεί να συνέβαλαν οι απαιτητικές εργασίες ή ένα ζεστό περιβάλλον — η δοκιμή δεν μπορεί να ξεχωρίσει την αιτία. Αν ζεσταίνεται ασυνήθιστα και σε ελαφριά καθημερινή χρήση, χωρίς ζεστό περιβάλλον, ζήτησε τεχνικό έλεγχο. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή τη μέτρηση.",
                    "The battery became warmer than usual during stress. Let the phone cool. Heavy tasks or a warm environment may have contributed; this test cannot establish the cause. If it gets unusually hot during light everyday use in a normal environment, seek technical assessment. No repeat stress test is needed for this reading alone.");
        }

        if (systemLimited) {
            return result(Tone.NEUTRAL, greek,
                    "Το σύστημα Android περιόρισε την καταπόνηση της συσκευής σου, με αποτέλεσμα να μην ολοκληρωθούν οι μετρήσεις που χρειαζόμουν. Αυτό μπορεί να οφείλεται στις ρυθμίσεις προστασίας ή εξοικονόμησης ενέργειας. Δεν μπορώ να αξιολογήσω την μπαταρία από αυτή τη δοκιμή και το αποτέλεσμα δεν σημαίνει ότι υπάρχει βλάβη. Δεν χρειάζεται άμεση επανάληψη.",
                    "Android limited the device workload, preventing completion of the measurements needed. Device protection or power-saving settings may have contributed. This test cannot assess the battery, and the incomplete result does not indicate a fault. An immediate repeat is not needed.");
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
                    "Παρατήρησα ηλεκτρική αστάθεια κατά την καταπόνηση. Αυτό δεν αποδεικνύει ότι η μπαταρία χρειάζεται αντικατάσταση. Αν το κινητό παρουσιάζει προβλήματα στην καθημερινή χρήση, όπως ξαφνικά σβησίματα ή αστάθεια, ζήτησε τεχνικό έλεγχο για να διαπιστωθεί η αιτία. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή την ένδειξη.",
                    "The stress test recorded electrical instability. This alone does not prove the battery needs replacing. If you have unexpected shutdowns or instability in everyday use, seek a technician's assessment to establish the cause. A second stress test is not required for this reading alone.");
        }
        if (gaugeDiscrepancyFlag) {
            return result(Tone.CAUTION, greek,
                    "Η ένδειξη φόρτισης της μπαταρίας δεν ήταν απόλυτα συνεπής στη δοκιμή. Αν δεν σου δημιουργεί προβλήματα στην καθημερινή χρήση, μπορείς να αγνοήσεις αυτή την αστάθεια των μετρήσεων. Αν το ποσοστό πέφτει απότομα ή το κινητό σβήνει απρόσμενα, ζήτησε τεχνικό έλεγχο. Δεν χρειάζεται δεύτερη καταπόνηση μόνο γι' αυτή την ένδειξη.",
                    "The battery charge indicator was not fully consistent during this test. If it causes no problems in everyday use, you can disregard this measurement variation. Seek technical assessment if the percentage jumps suddenly or the phone unexpectedly shuts down. This finding alone does not require another stress test.");
        }
        if (!Float.isFinite(thermalRiseC) || thermalRiseC < -2f || thermalRiseC > 20f) {
            return result(Tone.NEUTRAL, greek,
                    "Πήραμε ηλεκτρικές μετρήσεις, αλλά δεν έχουμε αξιόπιστη εικόνα της αλλαγής θερμοκρασίας. Γι' αυτό δεν δίνουμε συνολική αξιολόγηση. Δεν σημαίνει ότι χρειάζεται αλλαγή μπαταρίας. Η επανάληψη είναι προαιρετική, όχι απαραίτητη· αν υπάρχει πρόβλημα στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο.",
                    "We recorded electrical readings, but the temperature change could not be assessed reliably, so we cannot give an overall assessment. This does not mean the battery needs replacing. Retesting is optional, not required; seek assessment if you have everyday-use problems.");
        }
        if (Float.isFinite(thermalRiseC) && thermalRiseC >= 6.5f) {
            return result(Tone.CAUTION, greek,
                    "Η θερμοκρασία της μπαταρίας ανέβηκε αισθητά στη δοκιμή, χωρίς όμως να φτάσει σε υψηλή απόλυτη θερμοκρασία. Αυτή η μεταβολή από μόνη της δεν σημαίνει ότι υπάρχει βλάβη ή ότι χρειάζεται αντικατάσταση. Δεν χρειάζεται να ξανακάνεις καταπόνηση μόνο γι' αυτό. Αν παρατηρείς ασυνήθιστη ζέστη στην κανονική χρήση, ζήτησε τεχνικό έλεγχο.",
                    "Battery temperature rose noticeably during stress, but the absolute temperature was not high. The rise alone does not establish a fault or need for replacement. No repeat stress test is needed for this alone. Seek assessment if the phone gets unusually hot during normal use.");
        }
        if ("Critical".equals(stressClass)) {
            // Experimental sag classification, NOT a confirmed battery fault.
            // A rebound can be observed even if voltage did not return to baseline.
            // Neither case alone warrants a replacement suggestion or retesting.
            if (voltageReturnedNearBaseline) {
                return result(Tone.POSITIVE, greek,
                        "Στην καταπόνηση μετρήθηκε αυξημένη πτώση τάσης. Μετά το φορτίο η τάση επέστρεψε κοντά στην αρχική της τιμή. Η ένδειξη αυτή δεν αποδεικνύει βλάβη και δεν δικαιολογεί από μόνη της αντικατάσταση μπαταρίας ή νέο τεστ. Αν η συσκευή λειτουργεί κανονικά, δεν χρειάζεται κάποια ενέργεια. Αν υπάρχουν ξαφνικά σβησίματα ή αστάθεια στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο. Αν δεν σε ικανοποιεί η πεσμένη αυτονομία, σκέψου την αντικατάσταση της μπαταρίας.",
                        "The stress test recorded an elevated voltage drop. Voltage returned close to its initial level after the load. This finding alone does not establish a fault or justify battery replacement or another stress test. No action is needed if the phone works normally. Seek technical assessment if unexpected shutdowns or instability occur in daily use. If battery life has declined and no longer meets your needs, you may consider replacing the battery.");
            }
            return result(Tone.POSITIVE, greek,
                    "Στην καταπόνηση μετρήθηκε αυξημένη πτώση τάσης. Δεν επιβεβαιώθηκε επιστροφή της τάσης κοντά στην αρχική της τιμή μετά το φορτίο. Αυτή η ένδειξη από μόνη της δεν αποδεικνύει βλάβη και δεν δικαιολογεί αντικατάσταση μπαταρίας ή νέο τεστ. Αν η συσκευή λειτουργεί κανονικά, δεν χρειάζεται κάποια ενέργεια. Αν εμφανίζονται ξαφνικά σβησίματα ή αστάθεια στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο. Αν δεν σε ικανοποιεί η πεσμένη αυτονομία, σκέψου την αντικατάσταση της μπαταρίας.",
                    "The stress test recorded an elevated voltage drop. A return close to the initial voltage after the load was not confirmed. This finding alone does not establish a fault or justify battery replacement or another stress test. No action is needed if the phone works normally. Seek technical assessment if unexpected shutdowns or instability occur in daily use. If battery life has declined and no longer meets your needs, you may consider replacing the battery.");
        }
        if ("Weak".equals(stressClass)) {
            return result(Tone.POSITIVE, greek,
                    "Η μπαταρία σου έχει σημάδια φυσιολογικής φθοράς, αλλά ανταποκρίθηκε αξιόπιστα στην καταπόνηση. Στη συγκεκριμένη δοκιμή δεν βρέθηκε άλλο πρόβλημα καλής λειτουργίας. Η αυτονομία της μπορεί να έχει μειωθεί, αλλά το 14Α δεν μετρά πόσες ώρες έχει χάσει. Μπορείς να συνεχίσεις να τη χρησιμοποιείς, εφόσον η συσκευή λειτουργεί κανονικά. Αν εμφανιστούν ξαφνικά σβησίματα ή αστάθεια, ζήτησε τεχνικό έλεγχο. Αν θέλεις μεγαλύτερη αυτονομία, μπορείς να επιλέξεις αντικατάσταση.",
                    "Your battery shows signs consistent with normal wear, but responded reliably under stress. No additional functional concern was found in this test. Runtime may have decreased, although Lab 14A does not measure hours lost. You may continue using it as long as the phone works normally. Seek technical assessment if unexpected shutdowns or instability occur. Replacement is an option if you want longer runtime.");
        }
        return result(Tone.POSITIVE, greek,
                "Η μπαταρία σου ανταποκρίθηκε άριστα στην καταπόνηση. Οι μετρήσεις της συγκεκριμένης δοκιμής ήταν φυσιολογικές. Δεν χρειάζεται κάποια ενέργεια από αυτό το αποτέλεσμα.",
                "Your battery responded excellently under stress, with normal readings in this test. No action is needed based on this result.");
    }
}
