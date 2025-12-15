package be.kdg.integration3.pawth.service.route.impl;

import jakarta.annotation.PostConstruct;
import org.openstreetmap.osmosis.osmbinary.BinaryParser;
import org.openstreetmap.osmosis.osmbinary.Osmformat;
import org.openstreetmap.osmosis.osmbinary.file.BlockInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OsmDataService {

    @Value("${osm.file}")
    private String osmFile;

    private final Map<Long, List<Long>> nodeToWays = new HashMap<>();
    private final Map<Long, Boolean> wayLit = new HashMap<>();
    private final Map<Long, List<Long>> wayNodes = new HashMap<>();
    private final Map<Long, String> waySurface = new HashMap<>();
    private final Map<Long, Double> nodeLat = new HashMap<>();
    private final Map<Long, Double> nodeLon = new HashMap<>();

    public Map<Long, List<Long>> getNodeToWays() { return nodeToWays; }
    public Map<Long, Boolean> getWayLit() { return wayLit; }
    public Map<Long, List<Long>> getWayNodes() { return wayNodes; }
    public Map<Long, String> getWaySurface() { return waySurface; }

    // Not used by the current strategy
    public double getNodeLat(long id) { return nodeLat.get(id); }
    public double getNodeLon(long id) { return nodeLon.get(id); }

    @PostConstruct
    public void loadOsm() throws Exception {
        Resource resource = new ClassPathResource(osmFile);
        try (InputStream fin = resource.getInputStream()) {
            BlockInputStream bis = new BlockInputStream(fin, new BinaryParser() {
                @Override
                public void complete() {
                    // Nothing needed here
                }

                @Override
                protected void parseRelations(List<Osmformat.Relation> list) {
                    // We do not need relations
                }

                @Override
                protected void parseDense(Osmformat.DenseNodes denseNodes) {
                    // We do not need dense nodes
                }

                @Override
                protected void parseNodes(List<Osmformat.Node> list) {
                    // We do not need individual nodes
                }

                @Override
                protected void parseWays(List<Osmformat.Way> ways) {
                    for (Osmformat.Way w : ways) {

                        boolean isHighway = false;
                        boolean lit = false;
                        String highwayType = null;
                        String surface = null;

                        List<Integer> keys = w.getKeysList();
                        List<Integer> vals = w.getValsList();

                        for (int i = 0; i < keys.size(); i++) {
                            String key = getStringById(keys.get(i));
                            String value = getStringById(vals.get(i));

                            if ("highway".equals(key)) {
                                isHighway = true;
                                highwayType = value;
                            }

                            if ("lit".equals(key) && "yes".equals(value)) {
                                lit = true;
                            }

                            if ("surface".equals(key)) {
                                surface = value;
                            }
                        }

                        // Skip non-highway ways
                        if (!isHighway) continue;

                        long wayId = w.getId();
                        wayLit.put(wayId, lit);
                        waySurface.put(wayId, surface);

                        List<Long> nodes = new ArrayList<>();
                        for (long nodeId : w.getRefsList()) {
                            nodes.add(nodeId);
                            nodeToWays.computeIfAbsent(nodeId, x -> new ArrayList<>()).add(wayId);
                        }
                        wayNodes.put(wayId, nodes);

                    }
                }

                @Override
                protected void parse(Osmformat.HeaderBlock headerBlock) {
                }
            });

            bis.process();
        }

    }

    public List<Long> getParkWays() {
        List<Long> parks = new ArrayList<>();
        for (Map.Entry<Long, String> entry : waySurface.entrySet()) {
            String surface = entry.getValue();
            if (surface != null &&
                    (surface.equals("grass") || surface.equals("dirt") || surface.equals("gravel"))) {
                parks.add(entry.getKey());
            }
        }
        return parks;
    }

}
