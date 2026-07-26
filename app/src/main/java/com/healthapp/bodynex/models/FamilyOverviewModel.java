package com.healthapp.bodynex.models;

import java.util.List;

public class FamilyOverviewModel {
    private int totalMembers;
    private int healthyCount;
    private int attentionCount;
    private int familyScore;
    private String summary;
    private List<FamilyMemberModel> members;

    public int getTotalMembers() { return totalMembers; }
    public int getHealthyCount() { return healthyCount; }
    public int getAttentionCount() { return attentionCount; }
    public int getFamilyScore() { return familyScore; }
    public String getSummary() { return summary; }
    public List<FamilyMemberModel> getMembers() { return members; }
}
