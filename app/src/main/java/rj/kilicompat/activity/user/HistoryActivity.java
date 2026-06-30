package rj.kilicompat.activity.user;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.activity.settings.login.LoginActivity;
import rj.kilicompat.activity.video.info.VideoInfoActivity;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.util.ImageLoader;
import rj.kilicompat.util.ToolsUtil;

public class HistoryActivity extends BaseActivity {

    private HistoryCardAdapter adapter;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_history;
    }

    @Override
    protected void loadOnStart() {
        if (!KiliCompatApp.isLogin()) {
            hideLoading();
            contentContainer.removeAllViews();
            showLoginRequired();
            return;
        }
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.historyApi.getHistory(0, 0);
            }
            @Override public void onSuccess(Object result) {
                ApiResult<List<VideoCard>> r = (ApiResult<List<VideoCard>>) result;
                if (!r.isSuccess()) { showError(new RuntimeException(r.message)); return; }
                showList(r.data);
            }
            @Override public void onError(Throwable t) { showError(t); }
        });
    }

    private void showLoginRequired() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(android.view.Gravity.CENTER);
        root.setPadding(40, 200, 40, 40);

        TextView tv = new TextView(this);
        tv.setTextSize(15);
        tv.setTextColor(0xFF666666);
        tv.setText("请先登录");
        root.addView(tv);

        TextView btn = new TextView(this);
        btn.setTextSize(15);
        btn.setTextColor(0xFFFFFFFF);
        btn.setBackgroundColor(0xFF00AEEC);
        btn.setPadding(40, 20, 40, 20);
        btn.setGravity(android.view.Gravity.CENTER);
        btn.setText("去登录");
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bLp.topMargin = 40;
        btn.setLayoutParams(bLp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(HistoryActivity.this, LoginActivity.class));
            }
        });
        root.addView(btn);
        contentContainer.addView(root);
    }

    private void showList(List<VideoCard> list) {
        if (list == null) list = Collections.emptyList();
        if (adapter == null) {
            ListView lv = new ListView(this);
            lv.setDivider(null);
            lv.setDividerHeight(0);
            lv.setOverScrollMode(ListView.OVER_SCROLL_NEVER);
            contentContainer.addView(lv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            adapter = new HistoryCardAdapter(this);
            lv.setAdapter(adapter);
            lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    VideoCard c = adapter.getItem(pos);
                    if (c == null) return;
                    Intent i = new Intent(HistoryActivity.this, VideoInfoActivity.class);
                    i.putExtra("aid", c.aid);
                    i.putExtra("bvid", c.bvid);
                    startActivity(i);
                }
            });
        }
        adapter.setData(list);
        hideLoading();
    }

    /** ─── 历史记录专用卡片适配器 ─── */
    static class HistoryCardAdapter extends BaseAdapter {
        private final LayoutInflater inflater;
        private final List<VideoCard> data = new ArrayList<>();

        HistoryCardAdapter(android.content.Context ctx) {
            this.inflater = LayoutInflater.from(ctx);
        }

        void setData(List<VideoCard> list) {
            data.clear();
            if (list != null) data.addAll(list);
            notifyDataSetChanged();
        }

        @Override public int getCount() { return data.size(); }
        @Override public VideoCard getItem(int pos) { return data.get(pos); }
        @Override public long getItemId(int pos) { return pos; }

        @Override
        public View getView(int pos, View cv, ViewGroup parent) {
            final VideoCard v = data.get(pos);
            ViewHolder h;
            if (cv == null) {
                cv = inflater.inflate(R.layout.item_history_card, parent, false);
                h = new ViewHolder();
                h.cover = (ImageView) cv.findViewById(R.id.iv_cover);
                h.title = (TextView) cv.findViewById(R.id.tv_title);
                h.up    = (TextView) cv.findViewById(R.id.tv_up);
                h.time  = (TextView) cv.findViewById(R.id.tv_time);
                h.progressLabel = (TextView) cv.findViewById(R.id.tv_progress_label);
                cv.setTag(h);
            } else {
                h = (ViewHolder) cv.getTag();
            }

            h.title.setText(v.title == null ? "" : v.title);

            // UP名
            String upName = (v.owner != null && v.owner.name != null) ? v.owner.name : "";
            h.up.setText(upName.isEmpty() ? "" : upName);

            // 时间
            if (v.viewAt > 0) {
                h.time.setText(ToolsUtil.formatPubdate(v.viewAt));
            } else {
                h.time.setText("");
            }

            // 观看进度
            if (v.progress > 0 && v.duration > 0) {
                h.progressLabel.setVisibility(View.VISIBLE);
                float pct = Math.min(1f, (float) v.progress / v.duration);
                int pctInt = (int) (pct * 100);
                if (pctInt >= 100) {
                    h.progressLabel.setText("看完");
                } else {
                    h.progressLabel.setText(pctInt + "%");
                }
            } else {
                h.progressLabel.setVisibility(View.GONE);
            }

            // 封面
            ImageLoader.load(cv.getContext(), h.cover, v.getCover(),
                    R.drawable.bg_cover_placeholder);

            return cv;
        }

        static class ViewHolder {
            ImageView cover;
            TextView title;
            TextView up;
            TextView time;
            TextView progressLabel;
        }
    }
}
