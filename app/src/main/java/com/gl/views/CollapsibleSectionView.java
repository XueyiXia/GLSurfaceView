package com.gl.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gl.R;

public class CollapsibleSectionView extends LinearLayout {

    private TextView headerTextView;
    private ImageView chevronImageView;
    private ViewGroup contentContainer;

    private boolean isExpanded;
    private int animationDurationMs;
    private int contentLayoutResId;

    public CollapsibleSectionView(Context context) {
        super(context);
        init(context, null);
    }

    public CollapsibleSectionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public CollapsibleSectionView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, @Nullable AttributeSet attrs) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_collapsible_section, this, true);

        headerTextView = findViewById(R.id.collapsible_header_text);
        chevronImageView = findViewById(R.id.collapsible_header_chevron);
        contentContainer = findViewById(R.id.collapsible_content_container);

        String headerText = "";
        boolean expanded = false;
        int duration = 200;
        int layoutResId = 0;

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.CollapsibleSectionView);
            try {
                headerText = a.getString(R.styleable.CollapsibleSectionView_headerText);
                expanded = a.getBoolean(R.styleable.CollapsibleSectionView_expanded, false);
                duration = a.getInt(R.styleable.CollapsibleSectionView_animationDuration, 200);
                layoutResId = a.getResourceId(R.styleable.CollapsibleSectionView_contentLayout, 0);
            } finally {
                a.recycle();
            }
        }

        headerTextView.setText(headerText != null ? headerText : "");
        animationDurationMs = duration;
        contentLayoutResId = layoutResId;

        if (contentLayoutResId != 0) {
            LayoutInflater.from(getContext()).inflate(contentLayoutResId, contentContainer, true);
        }

        setExpandedInternal(expanded, false);

        View header = findViewById(R.id.collapsible_header);
        header.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle();
            }
        });
    }

    public void setHeaderText(CharSequence text) {
        headerTextView.setText(text);
    }

    public void setExpanded(boolean expanded) {
        setExpandedInternal(expanded, true);
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void toggle() {
        setExpandedInternal(!isExpanded, true);
    }

    private void setExpandedInternal(boolean expanded, boolean animate) {
        isExpanded = expanded;
        chevronImageView.animate().rotation(expanded ? 180f : 0f).setDuration(animationDurationMs).start();

        if (!animate) {
            contentContainer.clearAnimation();
            contentContainer.getLayoutParams().height = LayoutParams.WRAP_CONTENT;
            contentContainer.setVisibility(expanded ? VISIBLE : GONE);
            requestLayout();
            return;
        }

        if (expanded) {
            expandAnimated();
        } else {
            collapseAnimated();
        }
    }

    private void expandAnimated() {
        contentContainer.setVisibility(VISIBLE);
        int target = measureContentHeight();
        contentContainer.getLayoutParams().height = 0;
        contentContainer.requestLayout();

        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(animationDurationMs);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                int value = (int) valueAnimator.getAnimatedValue();
                contentContainer.getLayoutParams().height = value;
                contentContainer.requestLayout();
            }
        });
        animator.start();
    }

    private void collapseAnimated() {
        final int initialHeight = contentContainer.getHeight();
        ValueAnimator animator = ValueAnimator.ofInt(initialHeight, 0);
        animator.setDuration(animationDurationMs);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                int value = (int) valueAnimator.getAnimatedValue();
                contentContainer.getLayoutParams().height = value;
                contentContainer.requestLayout();
                if (value == 0) {
                    contentContainer.setVisibility(GONE);
                }
            }
        });
        animator.start();
    }

    private int measureContentHeight() {
        int widthSpec = MeasureSpec.makeMeasureSpec(getMeasuredWidth(), MeasureSpec.EXACTLY);
        int heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        contentContainer.measure(widthSpec, heightSpec);
        return contentContainer.getMeasuredHeight();
    }

    @Override
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        SavedState ss = new SavedState(superState);
        ss.expanded = isExpanded;
        return ss;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (!(state instanceof SavedState)) {
            super.onRestoreInstanceState(state);
            return;
        }
        SavedState ss = (SavedState) state;
        super.onRestoreInstanceState(ss.getSuperState());
        setExpandedInternal(ss.expanded, false);
    }

    static class SavedState extends BaseSavedState {
        boolean expanded;

        SavedState(Parcelable superState) {
            super(superState);
        }

        private SavedState(Parcel in) {
            super(in);
            expanded = in.readInt() == 1;
        }

        @Override
        public void writeToParcel(Parcel out, int flags) {
            super.writeToParcel(out, flags);
            out.writeInt(expanded ? 1 : 0);
        }

        public static final Creator<SavedState> CREATOR = new Creator<SavedState>() {
            @Override
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            @Override
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
    }
}
