package com.youssef.demo;

import com.youssef.demo.beans.Vehicle;
import com.youssef.demo.config.ProjectConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class DemoMainClass {

    public static void main(String[] args) {

        Vehicle vehicle = new Vehicle();
        vehicle.setName("Audi");

        System.out.println("Non-Spring: " + vehicle.getName());

        var context =
                new AnnotationConfigApplicationContext(ProjectConfig.class);

        Vehicle veh = context.getBean(Vehicle.class);

        System.out.println("Spring: " + veh.getName());

        String hello = context.getBean(String.class);
        Integer num = context.getBean(Integer.class);

        System.out.println("String: " + hello);
        System.out.println("Integer: " + num);

        context.close();
    }
}
        /*
        We don’t need to do any explicit casting while fetching a bean from context.
        Spring is smart enough to look for a bean of the type you requested in its context.
        If such a bean doesn’t exist,Spring will throw an exception.
        * */