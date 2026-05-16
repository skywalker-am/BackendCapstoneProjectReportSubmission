package com.backendproject.productservice.dtos;


import lombok.*;

//@Getter
//@Setter

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
public class ExceptionDto{
    private String message;
    private String solution;


    public String getMessage(){
        return message;
    }

    public void setMessage(String message){
        this.message = message;
    }

    public String getSolution(){
        return solution;
    }

    public void setSolution(String solution){
        this.solution = solution;
    }

}
