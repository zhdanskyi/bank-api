package org.example.repasoexamen.data;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.repasoexamen.model.User;

import java.util.Optional;

public class DataSet  {
    //observable list
    private static ObservableList<User> userList = FXCollections.observableArrayList();
    //init list user1
    public static void initListUser(){
        //Int id , mail , pass
        userList.add(new User("admin","admin","admin@gmail.com","admin",0));
    }
    //remove user
    public static boolean removeUser(User user){
            return userList.remove(user);
    }
    //adduseer
    public static boolean addUser(User user){
        Optional<User> userOptional =userList.stream().filter(item->item.getMail().equalsIgnoreCase(user.getMail())).findAny();
        if (!userOptional.isPresent()){
                userList.add(user);
                return true;
        }
        return false;
    }

    //get login
    public static Object[] getLogin(String mail,String password){

        for (User item:userList){
            if (item.getPassword().equals(password) && item.getMail().equals(item)){
                return new Object[]{item.getMail(),item.getProfile()};
            }
        }
        return new Object[]{null, -1};
    }

    public static User getUserByMail(String mail){

        User user =userList.stream().filter(item->item.getMail().equalsIgnoreCase(mail)).findAny().get();
        return user;
        }

    public static Long getAdmins(){
        return userList.stream().filter(item-> item.getProfile()==0).count();
    }
}
