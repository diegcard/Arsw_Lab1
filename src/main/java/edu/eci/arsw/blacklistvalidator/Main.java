/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 *
 * @author Diego Cardenas
 */
public class Main {
    
    public static void main(String a[]){
        HostBlackListsValidator hblv=new HostBlackListsValidator();
        
        System.out.println("\n=== Testing clean IP (212.24.24.55) with 100 threads ===");
        List<Integer> cleanMultiple=hblv.checkHost("212.24.24.55", 100);
        System.out.println("The host was found in the following blacklists:"+cleanMultiple);
        
    }
    
}
