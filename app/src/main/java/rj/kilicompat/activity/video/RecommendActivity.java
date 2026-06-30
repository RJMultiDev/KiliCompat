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
import rj.kilicompat.adapter.VideoCardAdapter;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;

/**
 * 推荐列表
 * 端点参考 KiliKili IRecommendApi.getRecommend
 */
public class RecommendActivity extends BaseActivity {

    private VideoCardAdapter adapter;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_list_base;
    }

    @Override
    protected void loadOnStart() {
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.recommendApi.getRecommend(3, 15);
            }
            @Override public void onSuccess(Object result) {
                ApiResult<List<VideoCard>> r = (ApiResult<List<VideoCard>>) result;
                android.util.Log.d("KiliCompat", "Recommend onSuccess code=" + r.code + " msg=" + r.message + " data=" + (r.data == null ? "null" : r.data.size()));
                if (!r.isSuccess()) {
                    showError(new RuntimeException(r.message != null ? r.message : "code " + r.code));
                    return;
                }
                showList(r.data);
            }
            @Override public void onError(Throwable t) {
                android.util.Log.e("KiliCompat", "Recommend onError", t);
                showError(t);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private void showList(List<VideoCard> list) {
        if (list == null) list = java.util.Collections.emptyList();
        if (adapter == null) {
            ListView lv = new ListView(this);
            lv.setBackgroundColor(0xFFF7F8FA);
            lv.setDivider(getResources().getDrawable(android.R.color.transparent));
            lv.setDividerHeight(0);
            lv.setPadding(0, (int) (8 * getResources().getDisplayMetrics().density), 0, 0);
            lv.setClipToPadding(false);
            ((LinearLayout) contentContainer).addView(lv);
            adapter = new VideoCardAdapter(this);
            lv.setAdapter(adapter);
            lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    VideoCard c = (VideoCard) adapter.getItem(pos);
                    if (c == null) return;
                    Intent i = new Intent(RecommendActivity.this, VideoInfoActivity.class);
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
