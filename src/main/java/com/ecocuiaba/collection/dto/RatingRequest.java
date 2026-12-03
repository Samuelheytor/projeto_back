package com.ecocuiaba.collection.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RatingRequest {

    @NotNull
    @Min(1)
    @Max(5)
    private Short score;

    @Size(max = 1000)
    private String comment;
}