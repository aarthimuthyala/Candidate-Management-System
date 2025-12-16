package com.wipro.candidate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.util.DBUtil;

public class CandidateDAO {

    public String addCandidate(CandidateBean candidateBean) {
        String status = "FAIL";
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            // FIX: Added ClassNotFoundException to the catch block below
            con = DBUtil.getDBConn();
            
            if (con != null) {
                String sql = "INSERT INTO CANDIDATE_TBL VALUES(?, ?, ?, ?, ?, ?, ?)";
                ps = con.prepareStatement(sql);
                ps.setString(1, candidateBean.getId());
                ps.setString(2, candidateBean.getName());
                ps.setInt(3, candidateBean.getM1());
                ps.setInt(4, candidateBean.getM2());
                ps.setInt(5, candidateBean.getM3());
                ps.setString(6, candidateBean.getResult());
                ps.setString(7, candidateBean.getGrade());
                
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    status = "SUCCESS";
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            status = "FAIL";
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); if (con != null) con.close(); } catch (SQLException e) {}
        }
        return status;
    }

    public ArrayList<CandidateBean> getByResult(String criteria) {
        ArrayList<CandidateBean> list = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            // FIX: Added ClassNotFoundException to the catch block below
            con = DBUtil.getDBConn();
            
            String sql = "";
            
            if ("ALL".equalsIgnoreCase(criteria)) {
                sql = "SELECT * FROM CANDIDATE_TBL";
                ps = con.prepareStatement(sql);
            } else if ("PASS".equalsIgnoreCase(criteria) || "FAIL".equalsIgnoreCase(criteria)) {
                sql = "SELECT * FROM CANDIDATE_TBL WHERE RESULT = ?";
                ps = con.prepareStatement(sql);
                ps.setString(1, criteria.toUpperCase());
            } else {
                return null; 
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                CandidateBean cb = new CandidateBean();
                cb.setId(rs.getString(1));
                cb.setName(rs.getString(2));
                cb.setM1(rs.getInt(3));
                cb.setM2(rs.getInt(4));
                cb.setM3(rs.getInt(5));
                cb.setResult(rs.getString(6));
                cb.setGrade(rs.getString(7));
                list.add(cb);
            }
            
            if (list.isEmpty()) return null;
            
        } catch (SQLException | ClassNotFoundException e) {
            return null;
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (con != null) con.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public String generateCandidateId(String name) {
        String newId = "";
        Connection con = null;
        PreparedStatement psUpdate = null;
        PreparedStatement psSelect = null;
        ResultSet rs = null;
        
        try {
            // FIX: Added ClassNotFoundException to the catch block below
            con = DBUtil.getDBConn();
            
            // 1. Manually increment the sequence table (MySQL Simulation)
            String updateSql = "UPDATE CANDID_SEQ_SIM SET curr_val = curr_val + 1";
            psUpdate = con.prepareStatement(updateSql);
            psUpdate.executeUpdate();
            
            // 2. Fetch the new value
            String selectSql = "SELECT curr_val FROM CANDID_SEQ_SIM";
            psSelect = con.prepareStatement(selectSql);
            rs = psSelect.executeQuery();
            
            if (rs.next()) {
                int seqVal = rs.getInt(1);
                
                // Logic: First 2 letters of name (uppercase) + Sequence Value
                if (name != null && name.length() >= 2) {
                    newId = name.substring(0, 2).toUpperCase() + seqVal;
                } else {
                    newId = "XX" + seqVal; 
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { 
                if (rs != null) rs.close(); 
                if (psUpdate != null) psUpdate.close();
                if (psSelect != null) psSelect.close();
                if (con != null) con.close(); 
            } catch (SQLException e) {}
        }
        return newId;
    }
}