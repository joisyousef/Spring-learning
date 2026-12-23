package com.youssef.ex3.beans;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;


@Component
public class Vehicle implements InitializingBean {
    private String name;

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public void sayHello(){
        System.out.println("Prining Hello from Component Vehicle Bean");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.name = "Tesla";
    }
//    @PostConstruct
//    public void initalize(){
//        this.name = "Audi";
//    }

    @PreDestroy
    public void destroy(){
        System.out.println("Destroying Vehicle Bean");
    }
}
