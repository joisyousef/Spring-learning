package com.youssef.ex2.config;

import com.youssef.ex2.beans.Vehicle;
import org.springframework.context.annotation.*;

@Configuration
public class ProjectConfig {


    @Bean (name = "audiVehicle")
    Vehicle vehicle1() {
        var veh = new Vehicle();
        veh.setName("Audi");
        return veh;
    }

    @Bean (value = "hondaVehicle")
    Vehicle vehicle2() {
        var veh = new Vehicle();
        veh.setName("Honds");
        return veh;
    }

    @Primary
    @Bean ({"ferrariVehicle", "myFavouriteVehicle"})
    @Description("This is a Vehicle class bean")
    Vehicle vehicle3() {
        var veh = new Vehicle();
        veh.setName("Ferrari");
        return veh;
    }



}
