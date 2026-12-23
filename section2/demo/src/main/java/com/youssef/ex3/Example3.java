package com.youssef.ex3;

import com.youssef.ex3.beans.Vehicle;
import com.youssef.ex3.config.ProjectConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Example3 {

    public static void main(String[] args) {

        var context = new AnnotationConfigApplicationContext(ProjectConfig.class);
        Vehicle veh = context.getBean(Vehicle.class);
        System.out.println("test: " + veh.getName());
        veh.sayHello();
        context.close();
        }
}
