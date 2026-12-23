package com.youssef.ex4.beans;

public class Vehicle {

    public Vehicle() {
        System.out.println("Vehicle been created");
    }

    private String name;

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "name='" + name + '\'' +
                '}';
    }
}
