package fr.univlyon1.m1if.m1if03.resas_api.dto.jwt;

/**
 * DTO pour représenter le nom d'un utilisateur.
 */
public class NamePropertyUserResponseDto {
    private String name;

    public NamePropertyUserResponseDto(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
