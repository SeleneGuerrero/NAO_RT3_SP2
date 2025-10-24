package org.example;


import org.example.AuthorController;
import org.example.AuthorView;

public class Main {
    public static void main(String[] args) {
        AuthorView view = new AuthorView();
        AuthorController controller = new AuthorController(view);

        controller.getAuthorData("LSsXyncAAAAJ");
    }
}
