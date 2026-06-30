package rj.kilicompat.activity.video;

import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.List;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.activity.video.info.VideoInfoActivity;
import rj.kilicompat.adapter.RankingCardAdapter;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;

/** 排行榜（同 Precious 端点风格，调用 popular 第 1 页） */
public class RankingActivity extends BaseActivity {

    private RankingCardAdapter adapter;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_list_base;
    }

    @Override
    protected void loadOnStart() {
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.recommendApi.getRanking(0, "all");
            }
            @Override public void onSuccess(Object result) {
                ApiResult<List<VideoCard>> r = (ApiResult<List<VideoCard>>) result;
                if (!r.isSuccess()) { showError(new RuntimeException(r.message != null ? r.message : "code " + r.code)); return; }
                showList(r.data);
            }
            @Override public void onError(Throwable t) { showError(t); }
        });
    }

    @SuppressWarnings("deprecation")
    private void showList(List<VideoCard> list) {
        if (list == null) list = java.util.Collections.emptyList();
        if (adapter == null) {
            ListView lv = new ListView(this);
            lv.setBackgroundColor(0xFFF7F8FA);
            lv.setDivider(null);
            lv.setPadding(0, (int) (4 * getResources().getDisplayMetrics().density), 0, 0);
            lv.setClipToPadding(false);
            ((LinearLayout) contentContainer).addView(lv);
            adapter = new RankingCardAdapter(this);
            lv.setAdapter(adapter);
            lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    VideoCard c = (VideoCard) adapter.getItem(pos);
                    if (c == null) return;
                    Intent i = new Intent(RankingActivity.this, VideoInfoActivity.class);
                    i.putExtra("aid", c.aid);
                    i.putExtra("bvid", c.bvid);
                    startActivity(i);
                }
            });
        }
        adapter.setData(list);
        hideLoading();
    }
}
