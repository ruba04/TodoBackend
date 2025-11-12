package com.example.Learning;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Todo {
    private String id;
    private String text;
    private boolean completed;
}

