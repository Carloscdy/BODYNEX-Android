package com.healthapp.bodynex.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.healthapp.bodynex.fragments.OnboardingFragment;
import com.healthapp.bodynex.models.OnboardingItem;

import java.util.List;

public class OnboardingPagerAdapter
        extends FragmentStateAdapter {

    private final List<OnboardingItem> list;

    public OnboardingPagerAdapter(
            FragmentActivity activity,
            List<OnboardingItem> list) {

        super(activity);
        this.list = list;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        OnboardingItem item = list.get(position);

        return OnboardingFragment.newInstance(
                item.getImage(),
                item.getTitle(),
                item.getDescription()
        );
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}