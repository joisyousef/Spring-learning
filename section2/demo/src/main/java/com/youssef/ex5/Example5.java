package com.youssef.ex5;

import com.youssef.ex5.config.ProjectConfig;
import com.youssef.ex5.beans.Coffee;
import com.youssef.ex5.beans.CoffeeShop;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Example5 {

    public static void main(String[] args) {

        var context = new AnnotationConfigApplicationContext(ProjectConfig.class);
        var coffeeShop = context.getBean(CoffeeShop.class);
        Coffee coffee = coffeeShop.getCoffee();
        System.out.println(coffee.makeCoffee());
    }
}
