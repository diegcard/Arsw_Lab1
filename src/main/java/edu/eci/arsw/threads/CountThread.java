/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;

/**
 * Thread that prints numbers between A and B
 * @author hcadavid
 */
public class CountThread extends Thread {
    
    private int a;
    private int b;
    
    /**
     * Constructor for CountThread
     * @param a Starting number
     * @param b Ending number
     */
    public CountThread(int a, int b) {
        this.a = a;
        this.b = b;
    }
    
    @Override
    public void run() {
        for (int i = a; i <= b; i++) {
            System.out.println("Thread " + Thread.currentThread().getName() + ": " + i);
        }
    }
}
