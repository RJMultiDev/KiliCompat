package rj.kilicompat.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import rj.kilicompat.R;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.util.ImageLoader;
import rj.kilicompat.util.ToolsUtil;

/**
 * 排行榜专用适配器：在 VideoCard 上叠加 #N 序号徽章
 * 直接实现 getView 避免与父类 ViewHolder 模式冲突
 */
public class RankingCardAdapter extends BaseAdapter {

    private final Context ctx;
    private final android.view.LayoutInflater inflater;
    private final java.util.List<VideoCard> data = new java.util.ArrayList<>();

    public RankingCardAdapter(Context ctx) {
        this.ctx = ctx;
        this.inflater = android.view.LayoutInflater.from(ctx);
    }

    public void setData(java.util.List<VideoCard> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int position) { return data.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final VideoCard v = data.get(position);

        // If convertView is already a wrapped ranking view, reuse it
        if (convertView != null && convertView.getTag() instanceof RankWrapper) {
            RankWrapper rw = (RankWrapper) convertView.getTag();
            bindCardContent(rw.cardView, v);
            bindBadge(rw.badge, position + 1);
            return convertView;
        }

        // Create new card view
        View cardView = inflater.inflate(R.layout.view_video_card, parent, false);
        bindCardContent(cardView, v);

        // Create wrapper with badge overlay
        FrameLayout frame = new FrameLayout(ctx);
        frame.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(cardView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView badge = new TextView(ctx);
        badge.setTextSize(12);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setTextColor(0xFFFFFFFF);
        int padH = dp(8);
        int padV = dp(2);
        badge.setPadding(padH, padV, padH, padV);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.setMargins(dp(6), dp(6), 0, 0);
        badgeLp.gravity = Gravity.TOP | Gravity.START;
        frame.addView(badge, badgeLp);

        bindBadge(badge, position + 1);

        RankWrapper rw = new RankWrapper();
        rw.cardView = cardView;
        rw.badge = badge;
        frame.setTag(rw);

        return frame;
    }

    private void bindCardContent(View cardView, VideoCard v) {
        TextView title = (TextView) cardView.findViewById(R.id.tv_title);
        TextView up = (TextView) cardView.findViewById(R.id.tv_up);
        TextView stat = (TextView) cardView.findViewById(R.id.tv_stat);
        TextView duration = (TextView) cardView.findViewById(R.id.tv_duration);
        ImageView cover = (ImageView) cardView.findViewById(R.id.iv_cover);

        title.setText(v.title == null ? "" : v.title);
        String upName = v.owner != null ? v.owner.name : "";
        up.setText(upName);
        stat.setText(ToolsUtil.formatCount(v.stat.view) + "  " + ToolsUtil.formatCount(v.stat.danmaku));
        duration.setText(ToolsUtil.formatDuration(v.duration));
        duration.setVisibility(v.duration > 0 ? View.VISIBLE : View.GONE);
        ImageLoader.load(ctx, cover, v.getCover(), R.drawable.bg_cover_placeholder);

        cardView.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (listener != null) listener.onClick(v);
            }
        });
    }

    private void bindBadge(TextView badge, int rank) {
        badge.setText("#" + rank);
        if (rank == 1) {
            badge.setBackgroundResource(R.drawable.bg_rank_1);
        } else if (rank == 2) {
            badge.setBackgroundResource(R.drawable.bg_rank_2);
        } else if (rank == 3) {
            badge.setBackgroundResource(R.drawable.bg_rank_3);
        } else {
            badge.setBackgroundResource(R.drawable.bg_rank_n);
        }
    }

    private static int dp(float v) {
        return (int) (v * android.content.res.Resources.getSystem().getDisplayMetrics().density);
    }

    public interface OnItemClickListener {
        void onClick(VideoCard card);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener l) { this.listener = l; }

    static class RankWrapper {
        View cardView;
        TextView badge;
    }
}
