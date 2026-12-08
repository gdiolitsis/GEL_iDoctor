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
            boolean swellingProxyFlag,
            boolean gaugeDiscrepancyFlag,
            boolean electricalBehaviourFlag,
            float thermalRiseC,
            float batteryPeakC
    ) {
        // A temperature reading can be important even when the stress run
        // itself did not provide enough electrical evidence.
        if (Float.isFinite(batteryPeakC) && batteryPeakC >= 50f) {
            return result(Tone.CAUTION, greek,
                    "Η μπαταρία ζεστάθηκε πολύ κατά τη δοκιμή. Σταμάτησε την καταπόνηση και άφησε το κινητό να κρυώσει. Αν η έντονη ζέστη εμφανίζεται και στην κανονική χρήση, ζήτησε τεχνικό έλεγχο. Αν δεις διόγκωση ή αντιληφθείς ασυνήθιστη οσμή, σταμάτησε να χρησιμοποιείς τη συσκευή. Αυτή η μέτρηση δεν αποδεικνύει μόνη της ότι χρειάζεται νέα μπαταρία.",
                    "The battery became very hot during this test. Stop stressing it and let the phone cool. If unusual heat also occurs during normal use, seek a technician's assessment. Stop using the device if you notice swelling or an unusual smell. This reading alone does not establish a need for replacement.");
        }
        if (Float.isFinite(batteryPeakC) && batteryPeakC >= 45f) {
            return result(Tone.CAUTION, greek,
                    "Η μπαταρία ανέβασε αρκετή θερμοκρασία κατά την καταπόνηση. Άφησε τη συσκευή να κρυώσει. Δεν χρειάζεται να ξανακάνεις το τεστ μόνο γι' αυτό. Αν ζεσταίνεται ασυνήθιστα και στην καθημερινή χρήση, ζήτησε τεχνικό έλεγχο. Δεν αποδείχθηκε βλάβη ή ανάγκη αντικατάστασης.",
                    "The battery got quite warm during stress. Let the phone cool. You do not need another stress test for this finding alone. If it becomes unusually hot in everyday use, seek a technician's assessment. This does not establish a fault or a need for replacement.");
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
                    "Δεν συγκεντρώθηκαν αρκετές αξιόπιστες μετρήσεις για συμπέρασμα σχετικά με την μπαταρία. Δεν βρήκαμε απόδειξη ότι χρειάζεται αντικατάσταση, αλλά ούτε μπορούμε να αξιολογήσουμε τη λειτουργία της από αυτή τη δοκιμή. Μπορείς να επαναλάβεις τον έλεγχο μόνο αν θέλεις νέα μέτρηση· αν το κινητό παρουσιάζει προβλήματα, προτίμησε τεχνικό έλεγχο.",
                    "There were not enough reliable readings to assess the battery. This does not establish a need for replacement, but it does not confirm normal operation either. A new measurement is optional; seek a technician's assessment if the phone has symptoms.");
        }

        // These flags describe distinct observations. None proves physical
        // swelling, measured health percentage, or compulsory replacement.
        if (swellingProxyFlag) {
            return result(Tone.CAUTION, greek,
                    "Η δοκιμή βρήκε ασυνήθιστη ηλεκτρική συμπεριφορά. Αυτό ΔΕΝ σημαίνει ότι διαπιστώθηκε διόγκωση της μπαταρίας. Δεν χρειάζεται δεύτερη καταπόνηση για να το επιβεβαιώσεις. Αν βλέπεις πραγματικό φούσκωμα, ασυνήθιστη οσμή ή έντονη υπερθέρμανση, σταμάτησε τη χρήση και ζήτησε τεχνικό έλεγχο. Αλλιώς, ζήτησε αξιολόγηση αν υπάρχουν σβησίματα ή αστάθεια.",
                    "The test detected unusual electrical behaviour. It did NOT detect physical battery swelling. A second stress test is not needed to confirm this. Stop use and seek assessment if you actually see swelling, notice an unusual smell or experience severe overheating. Otherwise seek assessment if there are shutdowns or instability.");
        }
        if (voltageDropFlag || electricalBehaviourFlag) {
            return result(Tone.CAUTION, greek,
                    "Στην καταπόνηση καταγράφηκε ασυνήθιστη μεταβολή τάσης ή ηλεκτρική αστάθεια. Δεν σημαίνει αυτόματα ότι η μπαταρία χάλασε ή χρειάζεται αντικατάσταση — ούτε χρειάζεται να ξανακάνεις το τεστ μόνο γι' αυτό. Αν το κινητό σβήνει ξαφνικά, κολλάει ή ζεσταίνεται ασυνήθιστα, ζήτησε τεχνικό έλεγχο.",
                    "The stress test recorded an unusual voltage change or electrical instability. That alone does not mean the battery is faulty or must be replaced, and another stress test is not needed for this finding alone. Seek assessment if the phone unexpectedly shuts down, becomes unstable or heats up unusually.");
        }
        if (gaugeDiscrepancyFlag) {
            return result(Tone.CAUTION, greek,
                    "Η ένδειξη φόρτισης δεν ήταν απόλυτα συνεπής κατά τη δοκιμή. Το ποσοστό που βλέπεις στην οθόνη μπορεί μερικές φορές να μην ακολουθεί ομαλά την πραγματική κατανάλωση. Αυτό δεν αποδεικνύει χαλασμένη μπαταρία και δεν χρειάζεται νέα καταπόνηση. Αν το ποσοστό πέφτει ξαφνικά ή το κινητό κλείνει απρόσμενα, ζήτησε τεχνικό έλεγχο.",
                    "The battery-level indicator behaved inconsistently in this test. The on-screen percentage may not always change smoothly. This does not prove a battery fault and does not require another stress test. Seek assessment if the percentage drops suddenly or the phone shuts down unexpectedly.");
        }
        if ("Critical".equals(stressClass)) {
            return result(Tone.CAUTION, greek,
                    "Η τάση της μπαταρίας έπεσε περισσότερο από το αναμενόμενο κατά την καταπόνηση. Είναι ένδειξη που αξίζει να γνωρίζεις, όχι απόφαση για αλλαγή μπαταρίας. Ακόμη κι αν η ίδια ένδειξη εμφανιστεί ξανά, από μόνη της δεν σημαίνει αντικατάσταση. Μην καταπονείς ξανά τη συσκευή μόνο γι' αυτό. Αν παρουσιάζει ξαφνικά σβησίματα, έντονη αστάθεια ή ασυνήθιστη θέρμανση, ζήτησε τεχνικό έλεγχο.",
                    "Battery voltage dropped more than expected under stress. This is worth knowing, but it is not a decision to replace the battery. Even if repeated, this reading alone does not establish a replacement need. Do not rerun stress for this reason alone. Seek assessment if there are unexpected shutdowns, instability or unusual heat.");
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
                    "Φίλε, η μπαταρία σου δείχνει σημάδια φυσιολογικής φθοράς. Με τα χρόνια μπορεί να έχει χάσει μέρος της αντοχής της και να μη διαρκεί όσες ώρες διαρκούσε όταν ήταν καινούργια. Αυτό δεν σημαίνει ότι είναι χαλασμένη! Στη συγκεκριμένη δοκιμή ανταποκρίθηκε χωρίς πρόσθετες ανησυχητικές ηλεκτρικές ή θερμικές ενδείξεις. Αν σε καλύπτει στην καθημερινή χρήση, δεν χρειάζεται ούτε να την αλλάξεις ούτε να επαναλάβεις το τεστ. Αν η αυτονομία της δεν σε εξυπηρετεί πια, μπορείς να επιλέξεις αντικατάσταση. Αν εμφανιστούν απρόσμενα σβησίματα, έντονη υπερθέρμανση ή διόγκωση, χρειάζεται ξεχωριστός έλεγχος. Το τεστ δεν μετρά ακριβές ποσοστό υγείας ή απώλεια ωρών.",
                    "Your battery shows signs consistent with normal wear. As batteries age, they can lose some endurance and may not last as many hours as when they were new. That does not mean your battery is broken! In this test, it responded without additional concerning electrical or thermal signs. If it still meets your everyday needs, this result alone calls for neither replacement nor another stress test. Replacement is an option if battery life no longer suits you. Unexpected shutdowns, severe overheating or swelling need separate attention. This test does not measure an exact health percentage or hours of battery-life loss.");
        }
        return result(Tone.POSITIVE, greek,
                "Η μπαταρία σου ανταποκρίθηκε φυσιολογικά στη συγκεκριμένη δοκιμή. Δεν βρέθηκε κάτι που να απαιτεί ενέργεια ή δεύτερη καταπόνηση. Μπορείς να συνεχίσεις την καθημερινή χρήση. Η δοκιμή δεν μετρά ακριβές ποσοστό υγείας και δεν αποκλείει κάθε πιθανό πρόβλημα.",
                "Your battery responded normally in this test. Nothing found here calls for action or another stress test. You can continue everyday use. This test does not measure an exact battery-health percentage or rule out every possible problem.");
    }
}
