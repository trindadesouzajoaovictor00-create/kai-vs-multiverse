package com.meujogo.fighter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Estado de adaptacao exclusivo do jogador Kai. O tempo e contado em frames fixos. */
public class KaiAdaptation {
    public static final int TEMPORARY_DURATION_FRAMES = 15 * 60;
    private static final int COPY_FLASH_FRAMES = 18;
    private String temporaryMoveId, temporaryMoveName;
    private int temporaryFrames, copyFlashFrames;
    private final ArrayList<String> permanentMoves = new ArrayList<String>(3);
    private final LinkedHashMap<String, Integer> usage = new LinkedHashMap<String, Integer>();

    public void beginMatch() {
        temporaryMoveId = null; temporaryMoveName = null;
        temporaryFrames = 0; copyFlashFrames = 0; usage.clear();
    }
    public void registerTemporaryMove(String moveId, String moveName) {
        if (moveId == null || moveName == null) return;
        temporaryMoveId = moveId; temporaryMoveName = moveName;
        temporaryFrames = TEMPORARY_DURATION_FRAMES; copyFlashFrames = COPY_FLASH_FRAMES;
    }
    public void update() {
        if (temporaryFrames > 0 && --temporaryFrames == 0) {
            temporaryMoveId = null; temporaryMoveName = null;
        }
        if (copyFlashFrames > 0) copyFlashFrames--;
    }
    public String getTemporaryMoveId() { return temporaryFrames > 0 ? temporaryMoveId : null; }
    public String getTemporaryMoveName() { return temporaryFrames > 0 ? temporaryMoveName : null; }
    public int getTemporaryFrames() { return temporaryFrames; }
    public boolean isCopyFlashActive() { return copyFlashFrames > 0; }
    public boolean hasTemporaryMove() { return getTemporaryMoveId() != null; }
    public void recordUse(String moveId) {
        if (moveId == null) return;
        Integer count = usage.get(moveId);
        usage.put(moveId, count == null ? 1 : count + 1);
    }
    public String getPermanentMoveId(int slot) {
        return slot >= 0 && slot < permanentMoves.size() ? permanentMoves.get(slot) : null;
    }
    public String learnMostUsedMove() {
        String bestId = null; int bestCount = 0;
        for (Map.Entry<String, Integer> entry : usage.entrySet()) {
            if (!permanentMoves.contains(entry.getKey()) && entry.getValue() > bestCount) {
                bestId = entry.getKey(); bestCount = entry.getValue();
            }
        }
        if (bestId == null || permanentMoves.contains(bestId) || permanentMoves.size() >= 3) return null;
        permanentMoves.add(bestId); return bestId;
    }
    public String serializePermanentMoves() {
        StringBuilder result = new StringBuilder();
        for (String moveId : permanentMoves) {
            if (result.length() > 0) result.append(',');
            result.append(moveId);
        }
        return result.toString();
    }
    public void loadPermanentMoves(String serialized) {
        permanentMoves.clear();
        if (serialized == null || serialized.trim().isEmpty()) return;
        for (String value : serialized.split(",")) {
            String moveId = value.trim();
            if (Fighter.isAdaptableMoveId(moveId) && !permanentMoves.contains(moveId)) {
                permanentMoves.add(moveId);
                if (permanentMoves.size() == 3) break;
            }
        }
    }
}
