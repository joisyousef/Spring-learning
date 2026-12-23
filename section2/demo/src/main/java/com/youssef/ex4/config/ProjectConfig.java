package com.youssef.ex4.config;

import com.youssef.ex4.beans.Vehicle;
import com.youssef.ex4.beans.Person;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {"com.youssef.ex4.beans"})
public class ProjectConfig {

    @Bean
    Vehicle vehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setName("Porch");
        return vehicle;
    }

    /*@Bean
    Person person() {
        Person person = new Person();
        person.setName("Lucy");
        person.setVehicle(vehicle());
        return person;
    }*/

    @Bean
    Person person(Vehicle vehicle) {
        Person person = new Person();
        person.setName("Youssef");
        person.setVehicle(vehicle);
        return person;
    }


}
