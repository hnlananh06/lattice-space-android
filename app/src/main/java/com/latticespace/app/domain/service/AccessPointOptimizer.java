package com.latticespace.app.domain.service;

import com.latticespace.app.domain.model.navigation.*;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Layered DP preserves user stop order and uses the same door on arrival and departure. */
public final class AccessPointOptimizer {
    public List<AccessPoint> choose(List<List<AccessPoint>> layers,DijkstraSolver solver) throws RoutingEngine.Failure {
        List<double[]> costs=new ArrayList<>();List<int[]> parents=new ArrayList<>();
        for(int i=0;i<layers.size();i++){
            if(Thread.currentThread().isInterrupted())throw new CancellationException();
            List<AccessPoint> current=layers.get(i);double[] cost=new double[current.size()];Arrays.fill(cost,Double.POSITIVE_INFINITY);int[] parent=new int[current.size()];Arrays.fill(parent,-1);
            if(i==0)Arrays.fill(cost,0);
            else for(int j=0;j<current.size();j++){AccessPoint to=current.get(j);List<AccessPoint> previous=layers.get(i-1);for(int k=0;k<previous.size();k++){AccessPoint from=previous.get(k);double candidate=costs.get(i-1)[k]+from.getLength()+solver.from(from.getAccessNodeId()).distanceTo(to.getAccessNodeId())+to.getLength();if(candidate<cost[j]){cost[j]=candidate;parent[j]=k;}}}
            costs.add(cost);parents.add(parent);
        }
        double[] last=costs.get(costs.size()-1);int best=-1;for(int j=0;j<last.length;j++)if(Double.isFinite(last[j])&&(best<0||last[j]<last[best]))best=j;
        if(best<0)throw new RoutingEngine.Failure(RouteError.Code.NO_PATH,"No continuous path connects all stops");
        List<AccessPoint> chosen=new ArrayList<>();for(int i=layers.size()-1;i>=0;i--){chosen.add(layers.get(i).get(best));best=parents.get(i)[best];}Collections.reverse(chosen);return Collections.unmodifiableList(chosen);
    }
}
