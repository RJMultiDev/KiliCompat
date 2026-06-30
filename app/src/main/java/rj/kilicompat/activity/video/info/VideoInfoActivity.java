package rj.kilicompat.activity.video.info;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.activity.settings.login.LoginActivity;
import rj.kilicompat.api.UserInfoApi;
import rj.kilicompat.api.VideoInfoApi;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.ui.widget.TagFlowLayout;
import rj.kilicompat.util.ImageLoader;
import rj.kilicompat.util.MsgUtil;
import rj.kilicompat.util.ToolsUtil;

public class VideoInfoActivity extends BaseActivity {

    private long aid;
    private String bvid;
    private VideoInfoApi.VideoDetail detail;

    // Views from XML
    private ImageView ivCover;
    private TextView tvDuration;
    private TextView tvTitle;
    private ImageView ivUpFace;
    private TextView tvUpName;
    private TextView tvUpFans;
    private TextView btnFollow;
    private TextView tvPlayCount;
    private TextView tvDanmakuCount;
    private TextView tvPubdate;
    private TextView tvLikeCount;
    private TextView tvCoinCount;
    private TextView tvFavCount;
    private TextView tvDesc;
    private LinearLayout tagsBox;
    private TagFlowLayout tagFlow;
    private LinearLayout relatedBox;
    private LinearLayout relatedList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        aid = getIntent().getLongExtra("aid", 0L);
        bvid = getIntent().getStringExtra("bvid");
        if (aid == 0L && (bvid == null || bvid.isEmpty())) {
            MsgUtil.toast(this, "缺少视频 id");
            finish();
            return;
        }
        super.onCreate(savedInstanceState);
        bindViews();
        setClickListeners();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_video_info;
    }

    private void bindViews() {
        ivCover = (ImageView) findViewById(R.id.iv_cover);
        tvDuration = (TextView) findViewById(R.id.tv_duration);
        tvTitle = (TextView) findViewById(R.id.tv_title);
        ivUpFace = (ImageView) findViewById(R.id.iv_up_face);
        tvUpName = (TextView) findViewById(R.id.tv_up_name);
        tvUpFans = (TextView) findViewById(R.id.tv_up_fans);
        btnFollow = (TextView) findViewById(R.id.btn_follow);
        tvPlayCount = (TextView) findViewById(R.id.tv_play_count);
        tvDanmakuCount = (TextView) findViewById(R.id.tv_danmaku_count);
        tvPubdate = (TextView) findViewById(R.id.tv_pubdate);
        tvLikeCount = (TextView) findViewById(R.id.tv_like_count);
        tvCoinCount = (TextView) findViewById(R.id.tv_coin_count);
        tvFavCount = (TextView) findViewById(R.id.tv_fav_count);
        tvDesc = (TextView) findViewById(R.id.tv_desc);
        tagsBox = (LinearLayout) findViewById(R.id.tags_box);
        tagFlow = (TagFlowLayout) findViewById(R.id.tag_flow);
        relatedBox = (LinearLayout) findViewById(R.id.related_box);
        relatedList = (LinearLayout) findViewById(R.id.related_list);
    }

    private void setClickListeners() {
        // Follow
        if (btnFollow != null) {
            btnFollow.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    MsgUtil.toast(VideoInfoActivity.this, "功能开发中");
                }
            });
        }

        // Like
        View btnLike = findViewById(R.id.btn_like);
        if (btnLike != null) {
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    MsgUtil.toast(VideoInfoActivity.this, "功能开发中");
                }
            });
        }

        // Coin
        View btnCoin = findViewById(R.id.btn_coin);
        if (btnCoin != null) {
            btnCoin.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    MsgUtil.toast(VideoInfoActivity.this, "功能开发中");
                }
            });
        }

        // Fav
        View btnFav = findViewById(R.id.btn_fav);
        if (btnFav != null) {
            btnFav.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    MsgUtil.toast(VideoInfoActivity.this, "功能开发中");
                }
            });
        }

        // Watch later
        View btnWatchLater = findViewById(R.id.btn_watch_later);
        if (btnWatchLater != null) {
            btnWatchLater.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    MsgUtil.toast(VideoInfoActivity.this, "功能开发中");
                }
            });
        }

        // Share
        View btnShare = findViewById(R.id.btn_share);
        if (btnShare != null) {
            btnShare.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    String url = bvid != null && !bvid.isEmpty()
                            ? "https://www.bilibili.com/video/" + bvid
                            : "https://www.bilibili.com/video/av" + aid;
                    share.putExtra(Intent.EXTRA_TEXT, (tvTitle != null ? tvTitle.getText() : "") + "\n" + url);
                    startActivity(Intent.createChooser(share, "分享到"));
                }
            });
        }

        // Open in browser
        View btnBrowser = findViewById(R.id.btn_open_browser);
        if (btnBrowser != null) {
            btnBrowser.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String url = bvid != null && !bvid.isEmpty()
                            ? "https://www.bilibili.com/video/" + bvid
                            : "https://www.bilibili.com/video/av" + aid;
                    Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
                    try { startActivity(i); }
                    catch (Exception e) { MsgUtil.toast(VideoInfoActivity.this, "无浏览器"); }
                }
            });
        }

        // Copy link
        View btnCopyLink = findViewById(R.id.btn_copy_link);
        if (btnCopyLink != null) {
            btnCopyLink.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String url = bvid != null && !bvid.isEmpty()
                            ? "https://www.bilibili.com/video/" + bvid
                            : "https://www.bilibili.com/video/av" + aid;
                    android.content.ClipboardManager cm = (android.content.ClipboardManager)
                            getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("url", url));
                        MsgUtil.toast(VideoInfoActivity.this, getString(R.string.copy_success));
                    }
                }
            });
        }

        // Play button: clicking the cover starts play
        if (ivCover != null) {
            ivCover.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!KiliCompatApp.isLogin()) {
                        startActivity(new Intent(VideoInfoActivity.this, LoginActivity.class));
                        return;
                    }
                    requestPlayUrl();
                }
            });
        }
    }

    @Override
    protected void loadOnStart() {
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.videoInfoApi.getDetail(aid, bvid);
            }
            @Override public void onSuccess(Object result) {
                ApiResult<VideoInfoApi.VideoDetail> r = (ApiResult<VideoInfoApi.VideoDetail>) result;
                if (!r.isSuccess() || r.data == null || r.data.card == null) {
                    showError(new RuntimeException(r.message != null ? r.message : "load fail"));
                    return;
                }
                detail = r.data;
                showDetail(detail);
                // Load tags and related in background
                loadTagsAndRelated();
            }
            @Override public void onError(Throwable t) { showError(t); }
        });
    }

    private void showDetail(final VideoInfoApi.VideoDetail d) {
        final VideoCard c = d.card;

        if (tvTitle != null) tvTitle.setText(c.title == null ? "" : c.title);

        if (ivCover != null) {
            ImageLoader.load(this, ivCover, c.getCover(), R.drawable.bg_cover_placeholder);
        }

        if (tvDuration != null) {
            if (d.pages != null && !d.pages.isEmpty()) {
                tvDuration.setText(ToolsUtil.formatDuration(d.pages.get(0).duration));
            } else {
                tvDuration.setText(ToolsUtil.formatDuration(c.duration));
            }
        }

        // UP info
        if (c.owner != null) {
            if (tvUpName != null) tvUpName.setText(c.owner.name);
            if (ivUpFace != null && !TextUtils.isEmpty(c.owner.face)) {
                String face = c.owner.face;
                if (face.startsWith("//")) face = "https:" + face;
                ImageLoader.load(this, ivUpFace, face, R.drawable.ic_face_default);
            }
        }

        // Stats
        if (tvPlayCount != null)
            tvPlayCount.setText("播放 " + ToolsUtil.formatCount(c.stat.view));
        if (tvDanmakuCount != null)
            tvDanmakuCount.setText("弹幕 " + ToolsUtil.formatCount(c.stat.danmaku));
        if (tvPubdate != null)
            tvPubdate.setText(ToolsUtil.formatPubdate(c.pubDate));
        if (tvLikeCount != null)
            tvLikeCount.setText(ToolsUtil.formatCount(c.stat.like));
        if (tvCoinCount != null)
            tvCoinCount.setText(ToolsUtil.formatCount(c.stat.coin));
        if (tvFavCount != null)
            tvFavCount.setText(ToolsUtil.formatCount(c.stat.favorite));

        // Description
        if (tvDesc != null) {
            String desc = c.desc;
            if (TextUtils.isEmpty(desc)) {
                tvDesc.setText("暂无简介");
                tvDesc.setTextColor(getResources().getColor(R.color.text_tertiary));
            } else {
                tvDesc.setText(desc);
                tvDesc.setTextColor(getResources().getColor(R.color.text_secondary));
            }
        }

        // UP fans (loaded separately if needed)
        if (tvUpFans != null) tvUpFans.setText("加载中...");
        loadUpFans(c.owner != null ? c.owner.mid : 0);
    }

    private void loadUpFans(final long mid) {
        if (mid == 0) {
            if (tvUpFans != null) tvUpFans.setText("");
            return;
        }
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.userInfoApi.getCard(mid);
            }
            @Override public void onSuccess(Object result) {
                ApiResult<UserInfoApi.UserCard> r = (ApiResult<UserInfoApi.UserCard>) result;
                if (r.isSuccess() && r.data != null) {
                    long fans = r.data.fans;
                    if (tvUpFans != null)
                        tvUpFans.setText(ToolsUtil.formatCount(fans) + " 粉丝");
                } else {
                    if (tvUpFans != null) tvUpFans.setText("");
                }
            }
            @Override public void onError(Throwable t) {
                if (tvUpFans != null) tvUpFans.setText("");
            }
        });
    }

    private void loadTagsAndRelated() {
        final long loadAid = aid;
        final String loadBvid = bvid;
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                ApiResult<List<VideoCard>> related = KiliCompatApp.videoInfoApi.getRelated(loadAid, loadBvid);
                return related;
            }
            @Override public void onSuccess(Object result) {
                @SuppressWarnings("unchecked")
                ApiResult<List<VideoCard>> r = (ApiResult<List<VideoCard>>) result;
                if (r.isSuccess() && r.data != null && !r.data.isEmpty()) {
                    showRelated(r.data);
                }
            }
            @Override public void onError(Throwable t) { /* ignore */ }
        });

        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.videoInfoApi.getTags(loadAid);
            }
            @Override public void onSuccess(Object result) {
                @SuppressWarnings("unchecked")
                ApiResult<List<String>> r = (ApiResult<List<String>>) result;
                if (r.isSuccess() && r.data != null && !r.data.isEmpty()) {
                    showTags(r.data);
                }
            }
            @Override public void onError(Throwable t) { /* ignore */ }
        });
    }

    private void showTags(List<String> tags) {
        if (tagsBox == null || tagFlow == null) return;
        tagsBox.setVisibility(View.VISIBLE);
        tagFlow.setTags(tags);
    }

    private void showRelated(List<VideoCard> list) {
        if (relatedBox == null || relatedList == null) return;
        relatedBox.setVisibility(View.VISIBLE);
        relatedList.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (final VideoCard card : list) {
            View item = inflater.inflate(R.layout.item_related_video, relatedList, false);

            ImageView ivCover = (ImageView) item.findViewById(R.id.iv_related_cover);
            TextView tvTitle = (TextView) item.findViewById(R.id.tv_related_title);
            TextView tvUp = (TextView) item.findViewById(R.id.tv_related_up);
            TextView tvStat = (TextView) item.findViewById(R.id.tv_related_stat);

            tvTitle.setText(card.title == null ? "" : card.title);
            tvUp.setText(card.owner != null ? card.owner.name : "");
            tvStat.setText(ToolsUtil.formatCount(card.stat.view) + " 播放  "
                    + ToolsUtil.formatCount(card.stat.danmaku) + " 弹幕");

            if (ivCover != null) {
                ImageLoader.load(this, ivCover, card.getCover(), R.drawable.bg_cover_placeholder);
            }

            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent i = new Intent(VideoInfoActivity.this, VideoInfoActivity.class);
                    i.putExtra("aid", card.aid);
                    i.putExtra("bvid", card.bvid);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }
            });

            relatedList.addView(item);

            // Divider
            if (list.indexOf(card) < list.size() - 1) {
                View divider = new View(this);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(getResources().getColor(R.color.divider));
                relatedList.addView(divider);
            }
        }
    }

    private void requestPlayUrl() {
        long cidVal = (detail != null && detail.card != null) ? detail.card.cid : 0;
        if (cidVal == 0 && detail != null && detail.pages != null && !detail.pages.isEmpty()) {
            cidVal = detail.pages.get(0).cid;
        }
        if (cidVal == 0) {
            MsgUtil.toast(this, "缺少 cid");
            return;
        }
        final long cid = cidVal;
        showLoading();
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.videoInfoApi.getPlayUrl(detail.card.aid, cid, 64);
            }
            @Override public void onSuccess(Object result) {
                hideLoading();
                ApiResult<org.json.JSONObject> r = (ApiResult<org.json.JSONObject>) result;
                if (!r.isSuccess() || r.data == null) {
                    MsgUtil.toast(VideoInfoActivity.this, "播放失败: " + r.message);
                    return;
                }
                org.json.JSONArray durs = r.data.optJSONArray("durl");
                if (durs != null && durs.length() > 0) {
                    String url = durs.optJSONObject(0).optString("url", "");
                    if (!url.isEmpty()) {
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setData(android.net.Uri.parse(url));
                        try { startActivity(i); }
                        catch (Exception e) { MsgUtil.toast(VideoInfoActivity.this, "无浏览器"); }
                        return;
                    }
                }
                MsgUtil.toast(VideoInfoActivity.this, "无播放地址");
            }
            @Override public void onError(Throwable t) {
                hideLoading();
                MsgUtil.toast(VideoInfoActivity.this, t.getMessage());
            }
        });
    }
}
