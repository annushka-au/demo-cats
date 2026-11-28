package com.ardcdemo.cats.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.ArrayList;
import java.util.List;

@Node("Cat")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Cat {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @Relationship(type = "PLAYS_WITH", direction = Relationship.Direction.OUTGOING)
    private List<Cat> playsWith = new ArrayList<>();

    @Relationship(type = "IS_SISTER", direction = Relationship.Direction.OUTGOING)
    private List<Cat> sisters = new ArrayList<>();

    @Relationship(type = "EATS", direction = Relationship.Direction.OUTGOING)
    private List<FoodConcept> eats = new ArrayList<>();

    /** Cats this cat is a parent of. Directed (unlike the symmetric IS_SISTER). */
    @Relationship(type = "IS_PARENT", direction = Relationship.Direction.OUTGOING)
    private List<Cat> children = new ArrayList<>();

    public Cat() {
    }

    public Cat(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Cat> getPlaysWith() {
        return playsWith;
    }

    public void setPlaysWith(List<Cat> playsWith) {
        this.playsWith = playsWith;
    }

    public List<Cat> getSisters() {
        return sisters;
    }

    public void setSisters(List<Cat> sisters) {
        this.sisters = sisters;
    }

    public List<FoodConcept> getEats() {
        return eats;
    }

    public void setEats(List<FoodConcept> eats) {
        this.eats = eats;
    }

    public List<Cat> getChildren() {
        return children;
    }

    public void setChildren(List<Cat> children) {
        this.children = children;
    }
}
