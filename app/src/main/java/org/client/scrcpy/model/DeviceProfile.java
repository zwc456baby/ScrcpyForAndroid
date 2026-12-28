package org.client.scrcpy.model;

import org.json.JSONObject;

import java.util.UUID;

/**
 * Per-device connection settings. Global preferences remain the default template
 * for new profiles, while an active profile is the source of truth at runtime.
 */
public class DeviceProfile {

    private String id;
    private String name;
    private String address;
    private int resolutionIndex;
    private int bitrateIndex;
    private int delayIndex;
    private int codecIndex;
    private int fpsIndex;
    private String videoEncoder;
    private boolean viewingMode;
    private boolean bottomControl;
    private boolean audioForward;

    public DeviceProfile() {
        this.id = UUID.randomUUID().toString();
        this.name = "";
        this.address = "";
        this.videoEncoder = "";
        this.audioForward = true;
    }

    public DeviceProfile(JSONObject json) {
        this();
        if (json == null) {
            return;
        }
        this.id = optString(json, "id", this.id);
        this.name = optString(json, "name", "");
        this.address = optString(json, "address", "");
        this.resolutionIndex = json.optInt("resolutionIndex", 0);
        this.bitrateIndex = json.optInt("bitrateIndex", 0);
        this.delayIndex = json.optInt("delayIndex", 0);
        this.codecIndex = json.optInt("codecIndex", 0);
        this.fpsIndex = json.optInt("fpsIndex", 0);
        this.videoEncoder = optString(json, "videoEncoder", "");
        this.viewingMode = json.optBoolean("viewingMode", false);
        this.bottomControl = json.optBoolean("bottomControl", false);
        this.audioForward = json.optBoolean("audioForward", true);
    }

    private static String optString(JSONObject json, String key, String fallback) {
        String value = json.optString(key, fallback);
        return value == null ? fallback : value;
    }

    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        try {
            json.put("id", id);
            json.put("name", name);
            json.put("address", address);
            json.put("resolutionIndex", resolutionIndex);
            json.put("bitrateIndex", bitrateIndex);
            json.put("delayIndex", delayIndex);
            json.put("codecIndex", codecIndex);
            json.put("fpsIndex", fpsIndex);
            json.put("videoEncoder", videoEncoder);
            json.put("viewingMode", viewingMode);
            json.put("bottomControl", bottomControl);
            json.put("audioForward", audioForward);
        } catch (Exception ignored) {
            // All values written here are primitives or Strings.
        }
        return json;
    }

    /** Strip an optional numeric port so "192.168.1.5:5555" matches "192.168.1.5". */
    public static String hostOf(String address) {
        if (address == null) {
            return "";
        }
        String value = address.trim();
        int colon = value.lastIndexOf(':');
        if (colon > 0 && colon < value.length() - 1 && !value.contains("]")
                && value.substring(colon + 1).matches("\\d+")) {
            return value.substring(0, colon);
        }
        return value;
    }

    public String getDisplayName() {
        return name == null || name.trim().isEmpty()
                ? (address == null || address.trim().isEmpty() ? "Unnamed" : address.trim())
                : name.trim();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address == null ? "" : address.trim();
    }

    public int getResolutionIndex() {
        return resolutionIndex;
    }

    public void setResolutionIndex(int resolutionIndex) {
        this.resolutionIndex = resolutionIndex;
    }

    public int getBitrateIndex() {
        return bitrateIndex;
    }

    public void setBitrateIndex(int bitrateIndex) {
        this.bitrateIndex = bitrateIndex;
    }

    public int getDelayIndex() {
        return delayIndex;
    }

    public void setDelayIndex(int delayIndex) {
        this.delayIndex = delayIndex;
    }

    public int getCodecIndex() {
        return codecIndex;
    }

    public void setCodecIndex(int codecIndex) {
        this.codecIndex = codecIndex;
    }

    public int getFpsIndex() {
        return fpsIndex;
    }

    public void setFpsIndex(int fpsIndex) {
        this.fpsIndex = fpsIndex;
    }

    public String getVideoEncoder() {
        return videoEncoder;
    }

    public void setVideoEncoder(String videoEncoder) {
        this.videoEncoder = videoEncoder == null ? "" : videoEncoder.trim();
    }

    public boolean isViewingMode() {
        return viewingMode;
    }

    public void setViewingMode(boolean viewingMode) {
        this.viewingMode = viewingMode;
    }

    public boolean isBottomControl() {
        return bottomControl;
    }

    public void setBottomControl(boolean bottomControl) {
        this.bottomControl = bottomControl;
    }

    public boolean isAudioForward() {
        return audioForward;
    }

    public void setAudioForward(boolean audioForward) {
        this.audioForward = audioForward;
    }
}
