package io.evently.events;
import jakarta.validation.constraints.*;
public record EventInput(
        @NotBlank @Size(min=5,max=120) String title,
        @NotBlank @Size(min=15,max=240) String summary,
        @NotBlank @Size(min=30,max=10000) String description,
        @NotBlank @Size(max=64) String categoryId,
        @NotBlank @Size(min=2,max=100) String location,
        @NotBlank @Size(min=2,max=150) String venue,
        @NotBlank @Size(min=3,max=250) String address,
        @NotBlank String startsAt,@NotBlank String endsAt,@NotBlank @Size(max=80) String timezone,
        @Min(0) @Max(100000000) long priceCents,@Min(1) @Max(100000) int capacity,
        @NotBlank @Pattern(regexp="conference|design|music|workshop|startup|wellness|food|community") String image,
        @NotBlank @Pattern(regexp="draft|published") String status) {}
