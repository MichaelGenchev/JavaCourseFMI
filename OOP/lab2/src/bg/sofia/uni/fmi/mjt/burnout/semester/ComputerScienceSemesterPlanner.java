package bg.sofia.uni.fmi.mjt.burnout.semester;

import bg.sofia.uni.fmi.mjt.burnout.exception.CryToStudentsDepartmentException;
import bg.sofia.uni.fmi.mjt.burnout.exception.InvalidSubjectRequirementsException;
import bg.sofia.uni.fmi.mjt.burnout.plan.SemesterPlan;
import bg.sofia.uni.fmi.mjt.burnout.subject.Category;
import bg.sofia.uni.fmi.mjt.burnout.subject.SubjectRequirement;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

import java.util.Arrays;

public final class ComputerScienceSemesterPlanner extends AbstractSemesterPlanner {


    @Override // Enroll to courses with better rating than other, without looking for needed amount per category.
    public UniversitySubject[] calculateSubjectList(SemesterPlan semesterPlan) throws InvalidSubjectRequirementsException {
        if (semesterPlan == null || semesterPlan.subjects() == null || semesterPlan.subjectRequirements() == null) {
            throw new IllegalArgumentException("Semester plan or its fields are missing");
        }

        int categoryCount = Category.values().length;
        boolean[] seenRequirementCategory = new boolean[categoryCount];
        for (SubjectRequirement req : semesterPlan.subjectRequirements()) {
            int c = req.category().ordinal();
            if (seenRequirementCategory[c]) {
                throw new InvalidSubjectRequirementsException("Duplicate category requirement");
            }
            seenRequirementCategory[c] = true;
        }

        UniversitySubject[] subjects = Arrays.copyOf(semesterPlan.subjects(), semesterPlan.subjects().length);
        Arrays.sort(subjects, (a, b) -> Integer.compare(b.rating(), a.rating()));

        UniversitySubject[] resultList = new UniversitySubject[subjects.length];
        int totalCredits = 0;
        int selectedCount = 0;

        for (UniversitySubject subj : subjects) {
            if (totalCredits >= semesterPlan.minimalAmountOfCredits()) {
                break;
            }
            resultList[selectedCount++] = subj;
            totalCredits += subj.credits();
        }

        if (totalCredits < semesterPlan.minimalAmountOfCredits()) {
            throw new CryToStudentsDepartmentException("Cannot cover semester credits");
        }

        return Arrays.copyOf(resultList, selectedCount);
    }
}
