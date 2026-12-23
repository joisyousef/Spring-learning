package com.youssef.ex1;

import com.youssef.ex1.beans.Vehicle;
import com.youssef.ex1.config.ProjectConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Example1 {

    public static void main(String[] args) {

        var context = new AnnotationConfigApplicationContext(ProjectConfig.class);
        Vehicle veh = context.getBean("vehicle1",Vehicle.class);
        System.out.println(veh.getName());

        Vehicle vehicle = (Vehicle) context.getBean("vehicle2");
        System.out.println(vehicle.getName());

    }
}
