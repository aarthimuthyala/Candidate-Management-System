package com.wipro.candidate.service;

import java.util.ArrayList;
import java.util.Scanner;
import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.dao.CandidateDAO;
import com.wipro.candidate.util.WrongDataException;

public class CandidateMain {

    // --- 1. Business Logic: Add Candidate ---
    public String addCandidate(CandidateBean candBean) {
        try {
            // Validation: Check Null or Empty Name
            if (candBean == null || candBean.getName() == null || candBean.getName().trim().length() < 2) {
                throw new WrongDataException();
            }
            
            // Validation: Check Marks Range
            // Allow -1 (Absent) and 0, but reject other negative numbers or > 100
            if ((candBean.getM1() < 0 && candBean.getM1() != -1) || candBean.getM1() > 100 || 
                (candBean.getM2() < 0 && candBean.getM2() != -1) || candBean.getM2() > 100 || 
                (candBean.getM3() < 0 && candBean.getM3() != -1) || candBean.getM3() > 100) {
                throw new WrongDataException();
            }

            CandidateDAO dao = new CandidateDAO();

            // Generate ID
            String generatedId = dao.generateCandidateId(candBean.getName());
            
            if (generatedId == null || generatedId.isEmpty()) {
                return "Error: ID Generation Failed";
            }
            candBean.setId(generatedId);

            // --- STRICT FAIL LOGIC ---
            // If any mark is 0 (Zero) OR -1 (Absent), the candidate FAILS immediately.
            if (candBean.getM1() <= 0 || candBean.getM2() <= 0 || candBean.getM3() <= 0) {
                candBean.setResult("FAIL");
                candBean.setGrade("No Grade");
            } 
            else {
                // Standard Logic for candidates who attempted all exams with > 0 marks
                int total = candBean.getM1() + candBean.getM2() + candBean.getM3();
                
                if (total >= 240) {
                    candBean.setResult("PASS");
                    candBean.setGrade("Distinction");
                } else if (total >= 180) {
                    candBean.setResult("PASS");
                    candBean.setGrade("First Class");
                } else if (total >= 150) {
                    candBean.setResult("PASS");
                    candBean.setGrade("Second Class");
                } else if (total >= 105) {
                    candBean.setResult("PASS");
                    candBean.setGrade("Third Class");
                } else {
                    candBean.setResult("FAIL");
                    candBean.setGrade("No Grade");
                }
            }

            // Save to DB (Even if FAIL, we save the record now)
            String dbStatus = dao.addCandidate(candBean);

            if ("SUCCESS".equals(dbStatus)) {
                return candBean.getId() + ":" + candBean.getResult();
            } else {
                return "Error";
            }

        } catch (WrongDataException e) {
            return "Data incorrect";
        }
    }

    // --- 2. Business Logic: Display Candidates ---
    public ArrayList<CandidateBean> displayAll(String criteria) {
        try {
            if ("PASS".equals(criteria) || "FAIL".equals(criteria) || "ALL".equals(criteria)) {
                return new CandidateDAO().getByResult(criteria);
            } else {
                throw new WrongDataException();
            }
        } catch (WrongDataException e) {
            return null;
        }
    }

    // --- 3. MAIN METHOD (Dynamic User Input) ---
    public static void main(String[] args) {
        CandidateMain service = new CandidateMain();
        Scanner sc = new Scanner(System.in);
        int choice = 0;

        System.out.println("--- CANDIDATE MANAGEMENT SYSTEM STARTED ---");

        do {
            System.out.println("\n--------------------------------");
            System.out.println("1. Add New Candidate");
            System.out.println("2. Display Candidates (ALL/PASS/FAIL)");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
            } else {
                sc.next(); 
                System.out.println("Invalid Input! Please enter a number.");
                continue;
            }
            
            switch (choice) {
            case 1:
                try {
                    System.out.print("Enter Name: ");
                    String name = sc.next();
                    
                    int m1 = -1, m2 = -1, m3 = -1;

                    // Exam 1
                    System.out.print("Is candidate present for Exam 1? (yes/no): ");
                    if (sc.next().equalsIgnoreCase("yes")) {
                        System.out.print("Enter Marks 1: ");
                        if (sc.hasNextInt()) m1 = sc.nextInt();
                        else sc.next();
                    } 

                    // Exam 2
                    System.out.print("Is candidate present for Exam 2? (yes/no): ");
                    if (sc.next().equalsIgnoreCase("yes")) {
                        System.out.print("Enter Marks 2: ");
                        if (sc.hasNextInt()) m2 = sc.nextInt();
                        else sc.next();
                    }

                    // Exam 3
                    System.out.print("Is candidate present for Exam 3? (yes/no): ");
                    if (sc.next().equalsIgnoreCase("yes")) {
                        System.out.print("Enter Marks 3: ");
                        if (sc.hasNextInt()) m3 = sc.nextInt();
                        else sc.next();
                    }

                    CandidateBean cb = new CandidateBean();
                    cb.setName(name);
                    cb.setM1(m1);
                    cb.setM2(m2);
                    cb.setM3(m3);

                    String result = service.addCandidate(cb);
                    System.out.println(">> Result: " + result);
                    
                } catch (Exception e) {
                    System.out.println(">> Error: Invalid input.");
                    sc.nextLine(); 
                }
                break;

            case 2:
                System.out.print("Enter Criteria (ALL / PASS / FAIL): ");
                String criteria = sc.next().toUpperCase();

                ArrayList<CandidateBean> list = service.displayAll(criteria);

                if (list == null || list.isEmpty()) {
                    System.out.println(">> No records found or Invalid Criteria.");
                } else {
                    System.out.println("\nID\tNAME\tRESULT\tGRADE");
                    System.out.println("------------------------------------");
                    for (CandidateBean c : list) {
                        System.out.println(c.getId() + "\t" + c.getName() + "\t" + c.getResult() + "\t" + c.getGrade());
                    }
                }
                break;

            case 3:
                System.out.println("Exiting Application...");
                break;

            default:
                System.out.println("Invalid Choice. Try 1, 2, or 3.");
            }

        } while (choice != 3);

        sc.close();
    }
}