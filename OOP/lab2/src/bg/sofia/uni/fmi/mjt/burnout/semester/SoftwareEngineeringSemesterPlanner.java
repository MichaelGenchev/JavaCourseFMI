package bg.sofia.uni.fmi.mjt.burnout.semester;

import bg.sofia.uni.fmi.mjt.burnout.exception.CryToStudentsDepartmentException;
import bg.sofia.uni.fmi.mjt.burnout.exception.InvalidSubjectRequirementsException;
import bg.sofia.uni.fmi.mjt.burnout.plan.SemesterPlan;
import bg.sofia.uni.fmi.mjt.burnout.subject.Category;
import bg.sofia.uni.fmi.mjt.burnout.subject.SubjectRequirement;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

import java.util.Arrays;

public final class SoftwareEngineeringSemesterPlanner extends AbstractSemesterPlanner {

    @Override
    public UniversitySubject[] calculateSubjectList(SemesterPlan semesterPlan) throws InvalidSubjectRequirementsException {
        if (semesterPlan == null || semesterPlan.subjects() == null || semesterPlan.subjectRequirements() == null) {
            throw new IllegalArgumentException("Semester plan or its fields are missing");
        }

        int categoryCount = Category.values().length;

        // Count subjects per category to size arrays precisely (no maps/lists).
        int[] counts = new int[categoryCount];
        for (UniversitySubject s : semesterPlan.subjects()) {
            counts[s.category().ordinal()]++;
        }

        UniversitySubject[][] subjectsByCategory = new UniversitySubject[categoryCount][];
        for (int i = 0; i < categoryCount; i++) {
            subjectsByCategory[i] = new UniversitySubject[counts[i]];
        }

        int[] fillIndex = new int[categoryCount];
        for (UniversitySubject s : semesterPlan.subjects()) {
            int c = s.category().ordinal();
            subjectsByCategory[c][fillIndex[c]++] = s;
        }

        // Track which original subjects are already chosen.
        boolean[] selected = new boolean[semesterPlan.subjects().length];
        // Result buffer (we'll trim it at the end).
        UniversitySubject[] resultList = new UniversitySubject[semesterPlan.subjects().length];
        int totalCredits = 0;
        int selectedCount = 0;
        boolean[] seenRequirementCategory = new boolean[categoryCount];

        // First, satisfy minimum counts per category with highest-credit subjects.
        for (SubjectRequirement req : semesterPlan.subjectRequirements()) {
            int c = req.category().ordinal();
            if (seenRequirementCategory[c]) {
                throw new InvalidSubjectRequirementsException("Duplicate category requirement");
            }
            seenRequirementCategory[c] = true;

            Arrays.sort(subjectsByCategory[c], (a, b) -> Integer.compare(b.credits(), a.credits()));

            if (subjectsByCategory[c].length < req.minAmountEnrolled()) {
                throw new CryToStudentsDepartmentException("Not enough subjects to cover requirements");
            }

            for (int i = 0; i < req.minAmountEnrolled(); i++) {
                UniversitySubject subj = subjectsByCategory[c][i];
                int idx = indexOf(semesterPlan.subjects(), subj);
                if (idx >= 0 && !selected[idx]) {
                    selected[idx] = true;
                    resultList[selectedCount++] = subj;
                    totalCredits += subj.credits();
                }
            }
        }

        // Then, if credits are still low, add remaining subjects with highest credits.
        if (totalCredits < semesterPlan.minimalAmountOfCredits()) {
            UniversitySubject[] remaining = new UniversitySubject[semesterPlan.subjects().length - selectedCount];
            int idx = 0;
            for (int i = 0; i < semesterPlan.subjects().length; i++) {
                if (!selected[i]) {
                    remaining[idx++] = semesterPlan.subjects()[i];
                }
            }

            Arrays.sort(remaining, (a, b) -> Integer.compare(b.credits(), a.credits()));

            for (UniversitySubject subj : remaining) {
                if (totalCredits >= semesterPlan.minimalAmountOfCredits()) {
                    break;
                }
                resultList[selectedCount++] = subj;
                totalCredits += subj.credits();
            }
        }

        if (totalCredits < semesterPlan.minimalAmountOfCredits()) {
            throw new CryToStudentsDepartmentException("Cannot cover semester credits");
        }

        return Arrays.copyOf(resultList, selectedCount);
    }

    private static int indexOf(UniversitySubject[] subjects, UniversitySubject target) {
        for (int i = 0; i < subjects.length; i++) {
            if (subjects[i] == target) {
                return i;
            }
        }
        return -1;
    }
}
