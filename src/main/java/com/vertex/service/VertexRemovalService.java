package com.vertex.service;

import com.vertex.model.Model;
import com.vertex.model.Polygon;
import com.vertex.model.Vector3f;
import com.vertex.model.Vector2f;
import java.util.*;

public class VertexRemovalService {
    public RemovalResult removeVertices(Model model, Set<Integer> verticesToRemove) {
        validateInput(model, verticesToRemove);

        Set<Integer> polygonsToRemove = findAffectedPolygons(model, verticesToRemove);

        // 2 из них без ОР не нужны
        ArrayList<Vector3f> newVertices = createNewVerticesList(model.vertices, verticesToRemove);
        ArrayList<Vector2f> newTextureVertices = new ArrayList<>(model.textureVertices);
        ArrayList<Vector3f> newNormals = new ArrayList<>(model.normals);
        ArrayList<Polygon> newPolygons = createNewPolygonsList(model.polygons, polygonsToRemove);

        Map<Integer, Integer> indexMapping = createIndexMapping(model.vertices.size(), verticesToRemove);

        updatePolygonIndices(newPolygons, indexMapping);

        model.vertices = newVertices;
        model.textureVertices = newTextureVertices;
        model.normals = newNormals;
        model.polygons = newPolygons;

        return new RemovalResult(
                verticesToRemove.size(),
                polygonsToRemove.size(),
                newVertices.size(),
                newPolygons.size()
        );
    }

    private void validateInput(Model model, Set<Integer> verticesToRemove) {
        if (model == null) {
            throw new IllegalArgumentException("Модель не может быть null");
        }
        if (verticesToRemove == null || verticesToRemove.isEmpty()) {
            throw new IllegalArgumentException("Список вершин для удаления пуст");
        }

        int vertexCount = model.vertices.size();
        for (int index : verticesToRemove) {
            if (index < 0 || index >= vertexCount) {
                throw new IllegalArgumentException("Недопустимый индекс вершины: " + index);
            }
        }
    }

    private Set<Integer> findAffectedPolygons(Model model, Set<Integer> verticesToRemove) {
        Set<Integer> affected = new HashSet<>();

        for (int i = 0; i < model.polygons.size(); i++) {
            Polygon polygon = model.polygons.get(i);
            for (int vertexIndex : polygon.getVertexIndices()) {
                if (verticesToRemove.contains(vertexIndex)) {
                    affected.add(i);
                    break;
                }
            }
        }

        return affected;
    }

    private ArrayList<Vector3f> createNewVerticesList(ArrayList<Vector3f> oldVertices, Set<Integer> verticesToRemove) {
        ArrayList<Vector3f> newVertices = new ArrayList<>();

        for (int i = 0; i < oldVertices.size(); i++) {
            if (!verticesToRemove.contains(i)) {
                newVertices.add(oldVertices.get(i));
            }
        }

        return newVertices;
    }

    private ArrayList<Polygon> createNewPolygonsList(ArrayList<Polygon> oldPolygons, Set<Integer> polygonsToRemove) {
        ArrayList<Polygon> newPolygons = new ArrayList<>();

        for (int i = 0; i < oldPolygons.size(); i++) {
            if (!polygonsToRemove.contains(i)) {
                newPolygons.add(oldPolygons.get(i));
            }
        }

        return newPolygons;
    }

    private Map<Integer, Integer> createIndexMapping(int vertexCount, Set<Integer> verticesToRemove) {
        Map<Integer, Integer> mapping = new HashMap<>();
        int newIndex = 0;

        for (int oldIndex = 0; oldIndex < vertexCount; oldIndex++) {
            if (!verticesToRemove.contains(oldIndex)) {
                mapping.put(oldIndex, newIndex);
                newIndex++;
            }
        }

        return mapping;
    }

    private void updatePolygonIndices(ArrayList<Polygon> polygons, Map<Integer, Integer> indexMapping) {
        for (Polygon polygon : polygons) {
            ArrayList<Integer> oldIndices = polygon.getVertexIndices();
            ArrayList<Integer> newIndices = new ArrayList<>();

            for (int oldIndex : oldIndices) {
                Integer newIndex = indexMapping.get(oldIndex);
                if (newIndex != null) {
                    newIndices.add(newIndex);
                }
            }

            polygon.setVertexIndices(newIndices);
        }
    }

    public static class RemovalResult {
        public final int removedVertices;
        public final int removedPolygons;
        public final int remainingVertices;
        public final int remainingPolygons;

        public RemovalResult(int removedVertices, int removedPolygons, int remainingVertices, int remainingPolygons) {
            this.removedVertices = removedVertices;
            this.removedPolygons = removedPolygons;
            this.remainingVertices = remainingVertices;
            this.remainingPolygons = remainingPolygons;
        }
    }
}