/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;

/**
 * Main class to test CountThread
 * @author hcadavid
 */
public class CountThreadsMain {
    
    public static void main(String a[]){
        // Create 3 threads with specific intervals
        CountThread thread1 = new CountThread(0, 99);
        CountThread thread2 = new CountThread(99, 199); 
        CountThread thread3 = new CountThread(200, 299);
        
        // Start threads with start() - concurrent execution
        System.out.println("=== Using start() - Concurrent execution ===");
        thread1.start();
        thread2.start();
        thread3.start();
        
        // Wait for threads to complete before showing run() example
        try {
            thread1.join();
            thread2.join();
            thread3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        System.out.println("\n=== Using run() - Sequential execution ===");
        // Create new threads for run() demonstration
        CountThread thread4 = new CountThread(0, 99);
        CountThread thread5 = new CountThread(99, 199); 
        CountThread thread6 = new CountThread(200, 299);
        
        // Call run() directly - sequential execution
        thread4.run();
        thread5.run();
        thread6.run();
    }
}
