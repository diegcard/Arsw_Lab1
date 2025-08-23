/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 *
 * @author hcadavid
 */
public class Main {
    
    public static void main(String a[]){
        HostBlackListsValidator hblv=new HostBlackListsValidator();
        
        // Original test with single thread
        System.out.println("=== Testing with original single-threaded approach ===");
        List<Integer> blackListOcurrences=hblv.checkHost("200.24.34.55");
        System.out.println("The host was found in the following blacklists:"+blackListOcurrences);
        
        // Test with multiple threads
        System.out.println("\n=== Testing with 8 threads ===");
        List<Integer> blackListOcurrences8=hblv.checkHost("200.24.34.55", 8);
        System.out.println("The host was found in the following blacklists:"+blackListOcurrences8);
        
        // Test with dispersed IP
        System.out.println("\n=== Testing dispersed IP (202.24.34.55) with 1 thread ===");
        List<Integer> dispersedSingle=hblv.checkHost("202.24.34.55", 1);
        System.out.println("The host was found in the following blacklists:"+dispersedSingle);
        
        System.out.println("\n=== Testing dispersed IP (202.24.34.55) with 8 threads ===");
        List<Integer> dispersedMultiple=hblv.checkHost("202.24.34.55", 8);
        System.out.println("The host was found in the following blacklists:"+dispersedMultiple);
        
        // Test with clean IP
        System.out.println("\n=== Testing clean IP (212.24.24.55) with 1 thread ===");
        List<Integer> cleanSingle=hblv.checkHost("212.24.24.55", 1);
        System.out.println("The host was found in the following blacklists:"+cleanSingle);
        
        System.out.println("\n=== Testing clean IP (212.24.24.55) with 8 threads ===");
        List<Integer> cleanMultiple=hblv.checkHost("212.24.24.55", 8);
        System.out.println("The host was found in the following blacklists:"+cleanMultiple);
        
    }
    
}
