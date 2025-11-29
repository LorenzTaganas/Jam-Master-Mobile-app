package com.example.musicquizproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class LeaderboardAdapter extends BaseAdapter {
    private Context context;
    private List<Leaderboard.LeaderboardEntry> entries;

    public LeaderboardAdapter(Context context, List<Leaderboard.LeaderboardEntry> entries) {
        this.context = context;
        this.entries = entries;
    }

    @Override
    public int getCount() {
        return entries.size();
    }

    @Override
    public Object getItem(int position) {
        return entries.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void updateList(List<Leaderboard.LeaderboardEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_leaderboard, parent, false);
        }

        TextView rankText = row.findViewById(R.id.rankText);
        TextView nameText = row.findViewById(R.id.nameText);
        TextView scoreText = row.findViewById(R.id.scoreText);
        TextView difficultyText = row.findViewById(R.id.difficultyText);

        Leaderboard.LeaderboardEntry entry = entries.get(position);

        // Show rank as #1, #2, ...
        rankText.setText("#" + (position + 1));

        // Show only the first name, capitalized
        nameText.setText(capitalizeFirstName(entry.name));

        scoreText.setText("⭐" + entry.score);
        difficultyText.setText(entry.difficulty);
        switch (entry.difficulty) {
            case "Easy":
                difficultyText.setTextColor(context.getResources().getColor(R.color.greenEasy));
                break;
            case "Medium":
                difficultyText.setTextColor(context.getResources().getColor(R.color.yellowMedium));
                break;
            case "Hard":
                difficultyText.setTextColor(context.getResources().getColor(R.color.redHard));
                break;
        }

        return row;
    }

    // Helper method to capitalize only the first name
    private String capitalizeFirstName(String name) {
        if (name == null || name.isEmpty()) return "";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0];
        return Character.toUpperCase(first.charAt(0)) + first.substring(1).toLowerCase();
    }
}