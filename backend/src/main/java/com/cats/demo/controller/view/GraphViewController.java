package com.cats.demo.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the page; the graph itself is drawn client-side from /api/graph. */
@Controller
public class GraphViewController {

    @GetMapping("/graph-view")
    public String graphView() {
        return "graph-view";
    }
}
