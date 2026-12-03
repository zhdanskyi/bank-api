package org.example.repasoexamen.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    private int id;
    private String title;
    private String category;
    private double price;
    private int stock;


    public void mostrarDatos(){
        System.out.println("id = " + id);
        System.out.println("title = " + title);
        System.out.println("price = " + price);
        System.out.println("category = " + category);
    }

    @Override
    public String toString() {
        return String.format("ID: %d - %.2f $");


    }
}
