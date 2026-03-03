package com.K955.barito_Backend.Entity;

import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatSessionId implements Serializable {

    Long projectId;
    Long userId;

}
