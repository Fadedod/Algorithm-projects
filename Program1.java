/*
 * Name: <Fahad Qureshi>
 * EID: <Fmq76>
 * Course: <360c>
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;

/**
 * Your solution goes in this class.
 *
 * Please do not modify the other files we have provided for you, as we will use
 * our own versions of those files when grading your project. You are
 * responsible for ensuring that your solution works with the original version
 * of all the other files we have provided for you.
 *
 * That said, please feel free to add additional files and classes to your
 * solution, as you see fit. We will use ALL of your additional files when
 * grading your solution. However, do not add extra import statements to this file.
 */
public class Program1 extends AbstractProgram1 {
 private ArrayList<ArrayList<Integer>> universityPreferences;
 private ArrayList<ArrayList<Integer>> studentPreferences;
private ArrayList<Integer> universityCapacities;
private ArrayList<Integer> studentMatching;
private  int amountUn;
private  int amountSt;
    /**
     * Determines whether a candidate Matching represents a solution to the stable matching problem.
     * Study the description of a Matching in the project documentation to help you with this.
     */

    @Override
    public boolean isStableMatching(Matching problem) {
       amountUn = problem.getUniversityCount();
        amountSt = problem.getStudentCount();
        // gets the amounr of universities and students.

        universityPreferences = problem.getUniversityPreference();
         studentPreferences = problem.getStudentPreference();
        // an arrayList of students and universities preferences
        // ex [2,0,4,1,3], yniversity get(0);
        universityCapacities = problem.getUniversityPositions();
        // an arrayList of the capacities of each university
        // each university has postions = [2,3], university get(0) has 2 postions
        studentMatching = problem.getStudentMatching();
        // [0,3,4.-1] student get(0) is assigned to university 0, student get(3) is not assigned

        // Build mapping: university -> list of assigned students
        ArrayList<ArrayList<Integer>> assignedStudents = new ArrayList<>(amountUn);
        for (int university = 0; university < amountUn; university++) {
            assignedStudents.add(new ArrayList<Integer>());
            
            // [[2,3],[0.1]]
            // university 0 has students 2 and 3 assigned to it
            // which student each universiy has
        }
        for (int student = 0; student < amountSt; student++) {
            int assignedUniversity = studentMatching.get(student);
            if (assignedUniversity != -1) {
                assignedStudents.get(assignedUniversity).add(student);
                // add student to the list of assigned if no taken
                if (assignedUniversity < -1 || assignedUniversity >= amountUn) {
                    throw new IllegalArgumentException("Invalid");
                }
                // if the student is assigned to a university, add them to that universitys list
                // university has not been assigned a student,
            }
        }

        // no university exceeds its capacity and makes suresure univeristy dotn hav too much students
        for (int university = 0; university < problem.getUniversityCount(); university++) {
            if (assignedStudents.get(university).size() > universityCapacities.get(university)) {
                return false;
            }
        }

        int[][] universityRankings = new int[amountUn][amountSt];
        for (int university = 0; university < problem.getUniversityCount(); university++) {
            int rank = 0;
            for (int student : universityPreferences.get(university)) {
                universityRankings[university][student] = rank++;
                // universityRankings[0][2] = 0 if universityrankings[0] = 2,04,1,3
            }
        }

        int[][] studentRankings = new int[amountSt][amountUn];
        for (int student = 0; student < amountSt; student++) {
            int rank = 0;
            for (int university : studentPreferences.get(student)) {
                studentRankings[student][university] = rank++;
            }
        }

        // --- Blocking pair checks ---
        for (int student = 0; student < amountSt; student++) {
            int curU = studentMatching.get(student);

            for (int university = 0; university < amountUn; university++) {
                if (university == curU) continue;

                // student prefers university to current assignment?
                boolean studentPrefers;
                if (curU == -1) {
                    studentPrefers = studentPreferences.get(student).contains(university);
                } else {
                    studentPrefers = studentRankings[student][university] < studentRankings[student][curU];
                }
                // add if student is not assigned

                if (!studentPrefers) continue;

                ArrayList<Integer> currentlyAssigned = assignedStudents.get(university);

                if (currentlyAssigned.size() < universityCapacities.get(university)) {
                    return false; 
                }

                int leastP = currentlyAssigned.get(0);
                int worstRank = universityRankings[university][leastP];
                for (int candidate : currentlyAssigned) {
                    if (universityRankings[university][candidate] > worstRank) {
                        leastP = candidate;
                        worstRank = universityRankings[university][candidate];
                        // check if the proposed student is more preferred than the least preferred student
                    }
                }

                if (universityRankings[university][student] < worstRank) {
                    return false; 
                }
            }
        }

        return true;
    }

   
    @Override
    public Matching stableMatchingGaleShapley_universityoptimal(Matching problem) {
        int amountUn = problem.getUniversityCount();
        int amountSt = problem.getStudentCount();

        universityPreferences = problem.getUniversityPreference();
         studentPreferences = problem.getStudentPreference();
        universityCapacities = problem.getUniversityPositions();

        // student ranking
        int[][] Sranking = new int[amountSt][amountUn];
        for (int student = 0; student < amountSt; student++) {
            int rank = 0;
            for (int university : studentPreferences.get(student)) {
                Sranking[student][university] = rank++;
            }
        }

        ArrayList<Integer> fMatch = new ArrayList<>();
        for (int student = 0; student < amountSt; student++) {
            fMatch.add(-1);
            // studnets are initally un assigned
        }

        LinkedList<Integer> Unifree = new LinkedList<>();
        boolean[] NextU = new boolean[problem.getUniversityCount()];
        for (int university = 0; university < problem.getUniversityCount(); university++) {
            if (universityCapacities.get(university) > 0) {
                Unifree.add(university);
                NextU[university] = true;
                // only add universities with available positions   
            }
        }

        int[] proposals = new int[problem.getUniversityCount()];
        int[] filled = new int[problem.getUniversityCount()];

        while (!Unifree.isEmpty()) {
            // keep looping over free universities
            int university = Unifree.poll();
            //get the first free university
            NextU[university] = false;

            if (filled[university] >= universityCapacities.get(university) ||
                proposals[university] >= universityPreferences.get(university).size()) continue;
                // skip if university is full or has proposed to all students

            int student = universityPreferences.get(university).get(proposals[university]);
            proposals[university]++;
            // tracks the amount of proposals each university has made

             // if student is assigned to no university, assign them to this one
            if (fMatch.get(student) == -1) {
            
                fMatch.set(student, university);
                filled[university]++;
                if (filled[university] < universityCapacities.get(university) && !NextU[university]) {
                    Unifree.add(university);
                    NextU[university] = true;
                }
                // if student is assigned to no university, assign them to this one
                // if university still has free slots, add it back to the queue

            } else {
                int currentUniversity = fMatch.get(student);
                if (Sranking[student][university] < Sranking[student][currentUniversity]) {
                    fMatch.set(student, university);
                    filled[university]++;
                    filled[currentUniversity]--;
                    // if student assigned to a university, check if they prefer this one
                    // if they do, assign them to this one and free up a slot at their previous university

                    if (filled[currentUniversity] < universityCapacities.get(currentUniversity) &&
                        proposals[currentUniversity] < universityPreferences.get(currentUniversity).size() &&
                        !NextU[currentUniversity]) {
                        Unifree.add(currentUniversity);
                        NextU[currentUniversity] = true;
                    }
                    if (filled[university] < universityCapacities.get(university) &&
                        proposals[university] < universityPreferences.get(university).size() &&
                        !NextU[university]) {
                        Unifree.add(university);
                        NextU[university] = true;
                    }
                } else {
                    if (filled[university] < universityCapacities.get(university) &&
                        proposals[university] < universityPreferences.get(university).size() &&
                        !NextU[university]) {
                        Unifree.add(university);
                        NextU[university] = true;
                    }
                }
            }
        }

        problem.setStudentMatching(fMatch);
        return problem;
    }

    @Override
    public Matching stableMatchingGaleShapley_studentoptimal(Matching problem) {
         amountUn = problem.getUniversityCount();
         amountSt = problem.getStudentCount();
         int filledSlotsCount = 0;

         universityPreferences = problem.getUniversityPreference();
       studentPreferences = problem.getStudentPreference();
        universityCapacities = problem.getUniversityPositions();

        // 0- prefered best
        int[][] Uranking = new int[amountUn][amountSt];
        for (int university = 0; university < amountUn; university++) {
            int rank = 0;
            for (int student : universityPreferences.get(university)) {
                Uranking[university][student] = rank++;
                filledSlotsCount++;
            }
        }

        ArrayList<Integer> fMatch = new ArrayList<>();
        for (int student = 0; student < amountSt; student++) {
            fMatch.add(-1);
        }

        LinkedList<Integer> freeStudents = new LinkedList<>();
        for (int student = 0; student < amountSt; student++) {
            freeStudents.add(student);
            filledSlotsCount++;
        }

        int[] proposals = new int[amountSt];
        int[] filled = new int[amountUn];
        ArrayList<ArrayList<Integer>> Umatch = new ArrayList<>();
        for (int university = 0; university < amountUn; university++) {
            Umatch.add(new ArrayList<Integer>());
        }

        while (!freeStudents.isEmpty()) {
            // pick a free student
            int student = freeStudents.poll();
            if (proposals[student] >= studentPreferences.get(student).size()) continue;

            int university = studentPreferences.get(student).get(proposals[student]);
            proposals[student]++;


            if (filled[university] < universityCapacities.get(university)) {
                fMatch.set(student, university);
                Umatch.get(university).add(student);
                filled[university]++;
                // if the university has a free slot, assign the student to it
            } else {
                int leastPref = Umatch.get(university).get(0);
                for (int candidate : Umatch.get(university)) {
                    if (Uranking[university][candidate] > Uranking[university][leastPref]) {
                        leastPref = candidate;
                    }
                    // find least preferred student
                }

                if (Uranking[university][student] < Uranking[university][leastPref]) {
                    fMatch.set(student, university);
                    fMatch.set(leastPref, -1);
                    Umatch.get(university).remove((Integer) leastPref);
                    Umatch.get(university).add(student);
                    freeStudents.add(leastPref);
                    // student is prefered, added and least preferred student is now free
                } else {
                    if (proposals[student] < studentPreferences.get(student).size()) {
                        freeStudents.add(student);
                        // student remains free and will propose to next university
                    }
                }
            }
        }

        problem.setStudentMatching(fMatch);
        return problem;
    }
}
