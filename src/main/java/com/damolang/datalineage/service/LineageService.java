package com.damolang.datalineage.service;

import com.damolang.datalineage.dto.response.ColumnTraceResponse;
import com.damolang.datalineage.dto.response.LineageGraphResponse;
import com.damolang.datalineage.dto.response.LineageGraphResponse.Direction;
import com.damolang.datalineage.dto.response.LineageGraphResponse.LineageEdge;
import com.damolang.datalineage.dto.response.LineageGraphResponse.LineageNode;
import com.damolang.datalineage.entity.ColumnLineage;
import com.damolang.datalineage.entity.DataSource;
import com.damolang.datalineage.entity.Pipeline;
import com.damolang.datalineage.exception.ResourceNotFoundException;
import com.damolang.datalineage.repository.ColumnLineageRepository;
import com.damolang.datalineage.repository.DataSourceRepository;
import com.damolang.datalineage.repository.PipelineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LineageService {

    private final DataSourceRepository dataSourceRepository;
    private final PipelineRepository pipelineRepository;
    private final ColumnLineageRepository columnLineageRepository;

    public LineageService(DataSourceRepository dataSourceRepository,
                          PipelineRepository pipelineRepository,
                          ColumnLineageRepository columnLineageRepository) {
        this.dataSourceRepository = dataSourceRepository;
        this.pipelineRepository = pipelineRepository;
        this.columnLineageRepository = columnLineageRepository;
    }

    public LineageGraphResponse getUpstreamLineage(UUID datasourceId, int maxDepth) {
        return traverse(datasourceId, maxDepth, Direction.UPSTREAM);
    }

    public LineageGraphResponse getDownstreamLineage(UUID datasourceId, int maxDepth) {
        return traverse(datasourceId, maxDepth, Direction.DOWNSTREAM);
    }

    private LineageGraphResponse traverse(UUID datasourceId, int maxDepth, Direction direction) {
        if (maxDepth < 1) maxDepth = 1;

        DataSource root = dataSourceRepository.findByIdAndDeletedFalse(datasourceId)
                .orElseThrow(() -> new ResourceNotFoundException("DataSource", datasourceId));

        List<LineageNode> nodes = new ArrayList<>();
        List<LineageEdge> edges = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        Deque<UUID> currentLevel = new ArrayDeque<>();

        visited.add(datasourceId);
        currentLevel.add(datasourceId);

        for (int depth = 0; depth < maxDepth && !currentLevel.isEmpty(); depth++) {
            Deque<UUID> nextLevel = new ArrayDeque<>();
            while (!currentLevel.isEmpty()) {
                UUID currentId = currentLevel.pop();
                List<Pipeline> connected = direction == Direction.UPSTREAM
                        ? pipelineRepository.findByTargetId(currentId)
                        : pipelineRepository.findBySourceId(currentId);

                for (Pipeline p : connected) {
                    DataSource neighbor = direction == Direction.UPSTREAM ? p.getSource() : p.getTarget();
                    UUID neighborId = neighbor.getId();
                    UUID edgeSrc = direction == Direction.UPSTREAM ? neighborId : currentId;
                    UUID edgeTgt = direction == Direction.UPSTREAM ? currentId : neighborId;
                    edges.add(new LineageEdge(edgeSrc, edgeTgt, p.getId(), p.getName()));

                    if (visited.add(neighborId)) {
                        nodes.add(toNode(neighbor, depth + 1));
                        nextLevel.add(neighborId);
                    }
                }
            }
            currentLevel = nextLevel;
        }

        return new LineageGraphResponse(direction, maxDepth, toNode(root, 0), nodes, edges);
    }

    public ColumnTraceResponse traceColumn(UUID datasourceId, String column, int maxDepth) {
        if (maxDepth < 1) maxDepth = 1;

        DataSource ds = dataSourceRepository.findByIdAndDeletedFalse(datasourceId)
                .orElseThrow(() -> new ResourceNotFoundException("DataSource", datasourceId));

        List<ColumnTraceResponse.TraceStep> steps = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Deque<Frame> queue = new ArrayDeque<>();
        queue.add(new Frame(datasourceId, column, 0));
        visited.add(datasourceId + "::" + column);

        while (!queue.isEmpty()) {
            Frame frame = queue.poll();
            if (frame.depth >= maxDepth) continue;

            List<ColumnLineage> mappings =
                    columnLineageRepository.findByTargetDatasourceIdAndTargetColumn(frame.datasourceId, frame.column);

            for (ColumnLineage cl : mappings) {
                steps.add(new ColumnTraceResponse.TraceStep(
                        frame.depth + 1,
                        cl.getPipeline().getId(),
                        cl.getPipeline().getName(),
                        cl.getSourceDatasource().getId(),
                        cl.getSourceDatasource().getName(),
                        cl.getSourceColumn(),
                        cl.getTargetDatasource().getId(),
                        cl.getTargetDatasource().getName(),
                        cl.getTargetColumn(),
                        cl.getTransformation()
                ));

                String key = cl.getSourceDatasource().getId() + "::" + cl.getSourceColumn();
                if (visited.add(key)) {
                    queue.add(new Frame(cl.getSourceDatasource().getId(), cl.getSourceColumn(), frame.depth + 1));
                }
            }
        }

        return new ColumnTraceResponse(ds.getId(), ds.getName(), column, steps);
    }

    private LineageNode toNode(DataSource ds, int depth) {
        return new LineageNode(
                ds.getId(),
                ds.getName(),
                ds.getSchemaName(),
                ds.getOwner(),
                ds.getClassification(),
                depth
        );
    }

    private record Frame(UUID datasourceId, String column, int depth) {}
}
