package rj.kilicompat.activity.base;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import rj.kilicompat.R;

/**
 * 异步加载页基类（KiliKili 风格的 loadOnStart + BaseActivity 异步加载）
 * 替代 BiliTerminal 风格的写法
 */
public abstract class BaseActivity extends InstanceActivity {

    protected LinearLayout contentContainer;
    private View loadingView;
    private View errorView;
    private boolean isFirstResume = true;
    private ViewGroup overlayHost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int layoutRes = getLayoutRes();
        if (layoutRes != 0) {
            setContentView(layoutRes);
            contentContainer = (LinearLayout) findViewById(R.id.content_container);
            // Find nearest FrameLayout ancestor for overlay placement
            overlayHost = findFrameLayoutAncestor(contentContainer);
        } else {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            contentContainer = new LinearLayout(this);
            contentContainer.setOrientation(LinearLayout.VERTICAL);
            contentContainer.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            root.addView(contentContainer);
            setContentView(root);
            overlayHost = null;
        }

        // Set up toolbar back button if present
        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { finish(); }
            });
        }

        // Set toolbar title from activity label
        TextView toolbarTitle = (TextView) findViewById(R.id.toolbar_title);
        if (toolbarTitle != null) {
            CharSequence title = getTitle();
            if (title != null) toolbarTitle.setText(title);
        }
    }

    /**
     * Override to provide XML layout. Return 0 to use programmatic layout (default).
     */
    protected int getLayoutRes() {
        return 0;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFirstResume) {
            isFirstResume = false;
            loadOnStart();
        }
    }

    protected abstract void loadOnStart();

    @SuppressWarnings("deprecation")
    protected void runAsync(final AsyncJob job) {
        showLoading();
        new AsyncTask<Void, Void, Object>() {
            @Override
            protected Object doInBackground(Void... voids) {
                try { return job.run(); }
                catch (Throwable t) { return t; }
            }
            @Override
            protected void onPostExecute(Object o) {
                if (o instanceof Throwable) {
                    showError((Throwable) o);
                    job.onError((Throwable) o);
                } else {
                    hideLoading();
                    job.onSuccess(o);
                }
            }
        }.execute();
    }

    protected void showLoading() {
        if (loadingView == null) {
            loadingView = getLayoutInflater().inflate(R.layout.view_loading, null, false);
        }
        addOverlay(loadingView);
        loadingView.setVisibility(View.VISIBLE);
        if (errorView != null) errorView.setVisibility(View.GONE);
    }

    protected void hideLoading() {
        if (loadingView != null) loadingView.setVisibility(View.GONE);
    }

    protected void showError(Throwable t) {
        hideLoading();
        if (errorView == null) {
            errorView = getLayoutInflater().inflate(R.layout.view_error, null, false);
            errorView.findViewById(R.id.btn_retry).setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { loadOnStart(); }
            });
        }
        TextView msg = (TextView) errorView.findViewById(R.id.tv_error);
        if (msg != null) {
            msg.setText(t != null && t.getMessage() != null ? t.getMessage() : getString(R.string.load_failed));
        }
        addOverlay(errorView);
        errorView.setVisibility(View.VISIBLE);
    }

    private void addOverlay(View child) {
        if (child.getParent() != null) return;
        if (overlayHost != null && overlayHost instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            ((FrameLayout) overlayHost).addView(child, lp);
        } else {
            // Fallback: add to contentContainer
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            contentContainer.addView(child, lp);
        }
    }

    private ViewGroup findFrameLayoutAncestor(View v) {
        ViewParent p = v != null ? v.getParent() : null;
        while (p instanceof View) {
            if (p instanceof FrameLayout) return (ViewGroup) p;
            p = ((View) p).getParent();
        }
        return null;
    }

    public interface AsyncJob {
        Object run() throws Exception;
        void onSuccess(Object result);
        void onError(Throwable t);
    }
}
