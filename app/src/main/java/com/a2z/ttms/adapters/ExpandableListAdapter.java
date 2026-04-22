package com.a2z.ttms.adapters;

import android.content.Context;
import android.graphics.Color;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.a2z.ttms.R;
import com.a2z.ttms.model.ChildModel;
import com.a2z.ttms.model.GroupModel;

import java.util.List;

public class ExpandableListAdapter extends BaseExpandableListAdapter {
    private final Context context;
    private final List<GroupModel> groupList;
    private final ExpandableListView expandableListView;
    private final SparseBooleanArray mSparseBooleanArray;

    public ExpandableListAdapter(Context context, List<GroupModel> groupList, ExpandableListView expandableListView, SparseBooleanArray checkedItems) {
        this.context = context;
        this.expandableListView = expandableListView;
        this.mSparseBooleanArray = checkedItems;
        this.groupList = groupList;
    }

    // Implement required methods for the adapter

    @Override
    public int getGroupCount() {
        return groupList.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return groupList.get(groupPosition).getChildList().size();
    }

    @Override
    public GroupModel getGroup(int groupPosition) {
        return groupList.get(groupPosition);
    }

    @Override
    public ChildModel getChild(int groupPosition, int childPosition) {
        return groupList.get(groupPosition).getChildList().get(childPosition);
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        // Inflate the group item layout
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.group_item_layout, parent, false);
        }

        // Get references to the views within the group item layout
        TextView fine = convertView.findViewById(R.id.fine);
        TextView violation = convertView.findViewById(R.id.violation);
        TextView code = convertView.findViewById(R.id.code);

        // Set data to the views
        GroupModel group = getGroup(groupPosition);
        fine.setText(group.getAmount());
        violation.setText(group.getViolation());
        code.setText(group.getCode());

        if (mSparseBooleanArray.get(groupPosition)) {
            convertView.setBackgroundColor(Color.GRAY);
        } else {
            convertView.setBackgroundColor(Color.WHITE);
        }

        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        // Inflate the child item layout
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.child_item2, parent, false);
        }

        // Get references to the views within the child item layout
        TextView violation = convertView.findViewById(R.id.violation);
        TextView fine = convertView.findViewById(R.id.fine);
        TextView code = convertView.findViewById(R.id.code);

        // Set data to the views
        ChildModel child = getChild(groupPosition, childPosition);
        violation.setText(child.getViolation());
        fine.setText(child.getAmount());
        code.setText(String.valueOf(child.getCode()));

        if (mSparseBooleanArray.get(groupPosition)) {
            convertView.setBackgroundColor(Color.GRAY);
        } else {
            convertView.setBackgroundColor(Color.WHITE);
        }

        return convertView;
    }

    // Implement the remaining methods for your specific needs

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    public void expandAllGroups() {
        int groupCount = getGroupCount();
        for (int i = 0; i < groupCount; i++) {
            expandableListView.expandGroup(i);
        }
    }


}

