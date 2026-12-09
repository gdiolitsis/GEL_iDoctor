package com.gel.cleaner;

/**
 * User-facing interpretation of the Lab 14A stress-test evidence.
 * No battery SoH, remaining lifetime or unconditional safety is inferred.
 * Pure Java so all decision paths can be tested without Android hardware.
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

    public static Decision evaluate(
            boolean greek,
            String stressClass,
            boolean fullValidRun,
            boolean systemLimited,
            boolean voltageDropFlag,
            boolean swellingProxyFlag, // Legacy caller argument; deliberately ignored.
            boolean gaugeDiscrepancyFlag,
            boolean electricalBehaviourFlag,
            float thermalRiseC,
            float batteryPeakC
    ) {
        // Legacy call path retained for existing contract tests and callers.
        return evaluate(greek, stressClass, fullValidRun, systemLimited,
                voltageDropFlag, swellingProxyFlag, gaugeDiscrepancyFlag,
                electricalBehaviourFlag, thermalRiseC, batteryPeakC,
                Float.NaN, Float.NaN);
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
            float batteryPeakC,
            float measuredSagVolts,
            float measuredRecoveryVolts
    ) {
        boolean knownClass = "Weak".equals(stressClass) ||
                "Critical".equals(stressClass) ||
                "Normal".equals(stressClass) ||
                "Good".equals(stressClass) ||
                "Excellent".equals(stressClass);

        if (systemLimited) {
            return new Decision(Tone.NEUTRAL, greek
                    ? "Η καταπόνηση περιορίστηκε και δεν ολοκληρώθηκαν οι μετρήσεις. Αυτό μπορεί να οφείλεται στις ρυθμίσεις προστασίας ή εξοικονόμησης ενέργειας της συσκευής σου. Επανέλαβε το τεστ όταν οι συνθήκες είναι κατάλληλες. Αν δεν ολοκληρωθούν ξανά οι μετρήσεις, αγνόησε το αποτέλεσμα αυτής της δοκιμής."
                    : "The stress load was limited, so the required measurements were incomplete. This may be due to device protection or power-saving settings. Repeat the test under suitable conditions. If measurements are incomplete again, ignore this test result.");
        }
        if (!fullValidRun || !knownClass) {
            return new Decision(Tone.NEUTRAL, greek
                    ? "Δεν ολοκληρώθηκαν οι μετρήσεις που χρειάζομαι για αξιόπιστο συμπέρασμα. Επανέλαβε το τεστ. Αν δεν ολοκληρωθεί ξανά, αγνόησε το αποτέλεσμα της συγκεκριμένης δοκιμής."
                    : "Not all required measurements were completed. Repeat the test. If it remains incomplete, ignore this particular test result.");
        }

        // A large TEMPERATURE RISE is not the same as a HIGH ABSOLUTE
        // battery temperature. Both deserve a separate user-facing verdict.
        // 45°C is a conservative caution threshold, not proof of damage.
        boolean highAbsoluteTemp = Float.isFinite(batteryPeakC) && batteryPeakC >= 45f;
        boolean veryHighAbsoluteTemp = Float.isFinite(batteryPeakC) && batteryPeakC >= 50f;
        boolean largeTempRise = Float.isFinite(thermalRiseC) && thermalRiseC >= 6.5f;

        if (veryHighAbsoluteTemp) {
            return new Decision(Tone.CAUTION, greek
                    ? "Η μέγιστη θερμοκρασία της μπαταρίας ήταν υψηλή κατά τη δοκιμή. Άφησε τη συσκευή να κρυώσει πριν από νέα καταπόνηση. Αν παραμένει ασυνήθιστα θερμή ή επαναλαμβάνεται το εύρημα, ζήτησε τεχνικό έλεγχο."
                    : "Battery temperature reached a high absolute value during this test. Let the device cool before further stress. Seek assessment if it remains unusually hot or the finding recurs.");
        }

        if (highAbsoluteTemp) {
            return new Decision(Tone.CAUTION, greek
                    ? "Η θερμοκρασία της μπαταρίας σου αυξήθηκε κατά την καταπόνηση. Αυτό μπορεί να οφείλεται στην έντονη λειτουργία της συσκευής ή σε υψηλή θερμοκρασία του περιβάλλοντος. Άφησε τη συσκευή να κρυώσει σε δροσερό χώρο. Αν βρισκόσουν σε θερμό περιβάλλον, μπορείς να επαναλάβεις το τεστ σε φυσιολογική θερμοκρασία, αφού κρυώσει πλήρως η συσκευή. Αν η αυξημένη θερμοκρασία παραμένει, ζήτησε τη γνώμη ενός τεχνικού."
                    : "Your battery temperature increased during stress. This may be due to demanding activity or a hot environment. Let the device cool in a cooler place. If you were in a hot environment, you can repeat the test after the device cools. If elevated temperature persists, ask a technician.");
        }

        // Assess sag AND its measured recovery together, rather than alarming
        // users merely because sag crossed an experimental "Critical" band.
        // 35 mV near-baseline tolerance is an initial engineering criterion;
        // it must be calibrated across real devices before release.
        boolean validSag = Lab14SagRecoveryAssessment.hasSag(measuredSagVolts);
        boolean validRecovery = Lab14SagRecoveryAssessment.hasRecovery(measuredRecoveryVolts);
        if (validSag && !validRecovery) {
            return new Decision(Tone.NEUTRAL, greek
                    ? "Η πτώση τάσης καταγράφηκε, αλλά δεν μπόρεσα να μετρήσω την ανάκαμψη. Επανέλαβε το τεστ. Αν δεν μετρηθεί ξανά, μπορεί να οφείλεται στο λογισμικό ή στους περιορισμούς του Android. Αγνόησε αυτό το αποτέλεσμα μέτρησης."
                    : "Voltage sag was recorded, but recovery could not be measured. Repeat the test. If recovery is unavailable again, device software or Android restrictions may be responsible. Ignore this measurement result.");
        }
        if (validSag && validRecovery) {
            float remainingDrop = measuredSagVolts - measuredRecoveryVolts;
            boolean recoveredNearInitial = Lab14SagRecoveryAssessment.recoveredNearInitial(
                    measuredSagVolts, measuredRecoveryVolts);
            if (recoveredNearInitial && !voltageDropFlag
                    && !gaugeDiscrepancyFlag && !electricalBehaviourFlag) {
                if (!Float.isFinite(thermalRiseC) || thermalRiseC < -2f
                        || thermalRiseC > 20f) {
                    return new Decision(Tone.NEUTRAL, greek
                            ? "Η τάση ανέκαμψε, αλλά δεν ολοκληρώθηκαν οι θερμικές μετρήσεις."
                            : "Voltage recovered, but thermal readings were incomplete.");
                }
                if (largeTempRise) {
                    return new Decision(Tone.POSITIVE, greek
                            ? "Η θερμοκρασία της μπαταρίας σου αυξήθηκε αισθητά κατά την καταπόνηση, αλλά δεν έφτασε σε κρίσιμα επίπεδα. Αν έκανες το τεστ σε θερμό περιβάλλον ή αμέσως μετά από ένα απαιτητικό παιχνίδι, αυτή η αύξηση μπορεί να είναι απολύτως δικαιολογημένη."
                            : "Your battery temperature rose noticeably during stress, but did not reach critical levels. If you ran the test in a warm environment or right after a demanding game, this increase may be entirely understandable.");
                }
                if (measuredSagVolts >= 0.080f) {
                    return new Decision(Tone.POSITIVE, greek
                            ? "Η μπαταρία σου παρουσίασε αυξημένη πτώση τάσης στην καταπόνηση, αλλά ανέκαμψε πολύ καλά μετά τη δοκιμή."
                            : "Your battery showed an increased voltage drop under stress, but recovered very well afterward.");
                }
                return new Decision(Tone.POSITIVE, greek
                        ? "Η μπαταρία σου ανταποκρίθηκε άριστα στην καταπόνηση. Η τάση της επανήλθε κοντά στην αρχική τιμή."
                        : "Your battery responded very well under stress. Voltage returned close to its initial value.");
            }
            if (Lab14SagRecoveryAssessment.largeSagWithIncompleteRecovery(
                    measuredSagVolts, measuredRecoveryVolts)) {
                return new Decision(Tone.CAUTION, greek
                        ? "Η μπαταρία σου παρουσίασε μεγάλη πτώση τάσης κατά την καταπόνηση. Στη συνέχεια ανέκαμψε, αλλά δεν επανήλθε κοντά στην αρχική της τιμή. Αν παρατηρείς ότι το ποσοστό της μπαταρίας πέφτει απότομα κατά τη χρήση, σκέψου την αντικατάστασή της."
                        : "Your battery showed a large voltage drop during stress. It recovered partially but did not return close to its initial voltage. If the battery percentage drops suddenly during normal use, consider replacing it.");
            }
        }

        if ("Critical".equals(stressClass) || voltageDropFlag ||
                gaugeDiscrepancyFlag || electricalBehaviourFlag) {
            return new Decision(Tone.CAUTION, greek
                    ? "Καταγράφηκαν ενδείξεις αυξημένης πτώσης τάσης ή ηλεκτρικής ασυνέπειας υπό φορτίο. Μία δοκιμή δεν αποδεικνύει βλάβη ή ανάγκη αντικατάστασης. Επανάλαβε σε συγκρίσιμες συνθήκες και ζήτησε τεχνική εκτίμηση αν το εύρημα επιμένει ή εμφανίζονται συμπτώματα."
                    : "Increased voltage sag or electrical inconsistency was recorded under load. One test does not establish damage or a replacement need. Repeat under comparable conditions; seek assessment if the finding persists or symptoms occur.");
        }

        if (largeTempRise) {
            return new Decision(Tone.POSITIVE, greek
                    ? "Η θερμοκρασία της μπαταρίας σου αυξήθηκε αισθητά κατά την καταπόνηση, αλλά δεν έφτασε σε κρίσιμα επίπεδα. Αν έκανες το τεστ σε θερμό περιβάλλον ή αμέσως μετά από ένα απαιτητικό παιχνίδι, αυτή η αύξηση μπορεί να είναι απολύτως δικαιολογημένη."
                    : "Your battery temperature rose noticeably during stress, but did not reach critical levels. If you ran the test in a warm environment or right after a demanding game, this increase may be entirely understandable.");
        }

        if (!Float.isFinite(thermalRiseC) || thermalRiseC < -2f || thermalRiseC > 20f) {
            return new Decision(Tone.NEUTRAL, greek
                    ? "Η ηλεκτρική απόκριση καταγράφηκε, αλλά δεν υπάρχει επαρκής θερμική μέτρηση για συνολικό συμπέρασμα σχετικά με τη συνέχιση χρήσης. Επανάλαβε τη δοκιμή."
                    : "The electrical response was recorded, but temperature evidence is insufficient for an overall continued-use recommendation. Repeat the test.");
        }

        if ("Weak".equals(stressClass)) {
            return new Decision(Tone.POSITIVE, greek
                    ? "Η μπαταρία σου παρουσιάζει σημάδια φυσιολογικής φθοράς, αλλά ανταποκρίνεται αξιόπιστα στην καταπόνηση. Αυτό μπορεί να σημαίνει μειωμένη αυτονομία, όχι όμως πρόβλημα καλής λειτουργίας στη συγκεκριμένη δοκιμή. Μπορείς να συνεχίσεις να τη χρησιμοποιείς κανονικά. Αν η αυτονομία της δεν σε εξυπηρετεί πλέον, μπορείς να επιλέξεις την αντικατάστασή της."
                    : "Your battery shows signs of normal wear but responds reliably under stress. This may mean reduced runtime, not a functional problem observed in this test. You can continue normal use. If runtime no longer meets your needs, you may choose to replace it.");
        }

        return new Decision(Tone.POSITIVE, greek
                ? "Η μπαταρία σου ανταποκρίθηκε άριστα στην καταπόνηση. Δεν εντοπίστηκαν ανησυχητικές ενδείξεις κατά τη δοκιμή."
                : "Your battery responded very well under stress. No concerning findings were recorded during this test.");
    }
}
