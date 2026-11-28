package com.ardcdemo.cats.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

@Node("FoodConcept")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class FoodConcept {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    /**
     * SKOS-style broader concept: this node points to its parent in the
     * food taxonomy (e.g. Chicken -[:BROADER]-> Meat -[:BROADER]-> Food).
     * Null for the root concept.
     */
    @Relationship(type = "BROADER", direction = Relationship.Direction.OUTGOING)
    private FoodConcept broader;

    public FoodConcept() {
    }

    public FoodConcept(String name) {
        this.name = name;
    }

    public FoodConcept(String name, FoodConcept broader) {
        this.name = name;
        this.broader = broader;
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

    public FoodConcept getBroader() {
        return broader;
    }

    public void setBroader(FoodConcept broader) {
        this.broader = broader;
    }
}
