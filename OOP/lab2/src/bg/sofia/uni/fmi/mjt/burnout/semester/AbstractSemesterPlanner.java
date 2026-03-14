package bg.sofia.uni.fmi.mjt.burnout.semester;

import bg.sofia.uni.fmi.mjt.burnout.exception.DisappointmentException;
import bg.sofia.uni.fmi.mjt.burnout.subject.UniversitySubject;

public abstract sealed class AbstractSemesterPlanner implements SemesterPlannerAPI permits ComputerScienceSemesterPlanner, SoftwareEngineeringSemesterPlanner {
    private static final int DAYS_PER_JAR = 5;
    private static final int BABA_MULTIPLICATOR = 2;

    @Override
    public int calculateJarCount(UniversitySubject[] subjects, int maximumSlackTime, int semesterDuration) {
        if (subjects == null || maximumSlackTime <= 0 || semesterDuration <= 0 ) {
            throw new IllegalArgumentException("Invalid input");
        }

        double totalRelaxTime = 0.0;
        int totalStudyTime = 0;
        for (UniversitySubject subject : subjects ) {
            double categoryRelaxCoefficient = subject.category().getRelaxCoef();
            double subjectRelaxTime = subject.neededStudyTime() * categoryRelaxCoefficient;
            totalRelaxTime += subjectRelaxTime;
            totalStudyTime += subject.neededStudyTime();
        }

        int totalJarsForSemester = totalStudyTime / DAYS_PER_JAR;

        if (totalRelaxTime > maximumSlackTime ){
            throw new DisappointmentException("Baba e razocharovana");
        }

        if (totalRelaxTime + totalStudyTime > semesterDuration) {
            return totalJarsForSemester * BABA_MULTIPLICATOR;
        }

        return totalJarsForSemester;
    }
}
