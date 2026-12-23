package com.youssef.ex2;

import com.youssef.ex2.beans.Vehicle;
import com.youssef.ex2.config.ProjectConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Example3 {

    public static void main(String[] args) {

        var context = new AnnotationConfigApplicationContext(ProjectConfig.class);
        Vehicle veh = context.getBean("audiVehicle", Vehicle.class);
        System.out.println(veh.getName());

        Vehicle vehicle = (Vehicle) context.getBean("ferrariVehicle");
        System.out.println(vehicle.getName());


        var vhcle = context.getBean(Vehicle.class);
        System.out.println("Vehicle name from spring context is: " + vhcle.getName());

        var helloWorld = context.getBean(String.class);
        System.out.println("String value from spring context is: " + helloWorld);
    }
}
