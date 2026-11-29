package com.latticespace.app.domain.service;

import com.latticespace.app.domain.model.navigation.*;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Request-local shortest-path trees over the immutable, prevalidated adjacency index. */
public final class DijkstraSolver {
    private final NavigationGraph graph;
    private final Map<String,Tree> cache=new HashMap<>();
    public DijkstraSolver(NavigationGraph graph){this.graph=Objects.requireNonNull(graph);}
    private static final class Entry {final String node;final double distance;Entry(String node,double distance){this.node=node;this.distance=distance;}}
    public Tree from(String source){
        Tree cached=cache.get(source);if(cached!=null)return cached;
        if(!graph.getNodesById().containsKey(source))throw new IllegalArgumentException("Missing source node");
        Map<String,Double> distances=new HashMap<>();Map<String,GraphEdge> previous=new HashMap<>();
        PriorityQueue<Entry> queue=new PriorityQueue<>(Comparator.comparingDouble((Entry e)->e.distance).thenComparing(e->e.node));
        distances.put(source,0d);queue.add(new Entry(source,0));
        while(!queue.isEmpty()){
            if(Thread.currentThread().isInterrupted())throw new CancellationException();
            Entry current=queue.remove();if(Double.compare(current.distance,distances.getOrDefault(current.node,Double.POSITIVE_INFINITY))!=0)continue;
            // Adjacency is sorted by edge ID; equal-cost first discovery is stable.
            for(GraphEdge edge:graph.getAdjacency().get(current.node)){
                String next=edge.getFromNodeId().equals(current.node)?edge.getToNodeId():edge.getFromNodeId();double candidate=current.distance+edge.getWeight();
                if(candidate<distances.getOrDefault(next,Double.POSITIVE_INFINITY)){distances.put(next,candidate);previous.put(next,edge);queue.add(new Entry(next,candidate));}
            }
        }
        Tree result=new Tree(source,distances,previous);cache.put(source,result);return result;
    }
    public static final class Tree {
        private final String source;private final Map<String,Double> distances;private final Map<String,GraphEdge> previous;
        private Tree(String source,Map<String,Double> distances,Map<String,GraphEdge> previous){this.source=source;this.distances=distances;this.previous=previous;}
        public double distanceTo(String node){return distances.getOrDefault(node,Double.POSITIVE_INFINITY);}
        public List<GraphEdge> pathTo(String node){
            if(!Double.isFinite(distanceTo(node)))return Collections.emptyList();List<GraphEdge> path=new ArrayList<>();String cursor=node;
            while(!cursor.equals(source)){GraphEdge edge=previous.get(cursor);if(edge==null)throw new IllegalStateException("Incomplete shortest path");path.add(edge);cursor=edge.getFromNodeId().equals(cursor)?edge.getToNodeId():edge.getFromNodeId();}
            Collections.reverse(path);return Collections.unmodifiableList(path);
        }
    }
}
