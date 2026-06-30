package rj.kilicompat.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import rj.kilicompat.R;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.util.ImageLoader;
import rj.kilicompat.util.ToolsUtil;

/** 视频卡片列表适配器 */
public class VideoCardAdapter extends BaseAdapter {

    private final Context ctx;
    private final LayoutInflater inflater;
    private final List<VideoCard> data = new ArrayList<>();

    public VideoCardAdapter(Context ctx) {
        this.ctx = ctx;
        this.inflater = LayoutInflater.from(ctx);
    }

    public void setData(List<VideoCard> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    public void append(List<VideoCard> list) {
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int position) { return data.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final VideoCard v = data.get(position);
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.view_video_card, parent, false);
            h = new ViewHolder();
            h.cover = (ImageView) convertView.findViewById(R.id.iv_cover);
            h.title = (TextView) convertView.findViewById(R.id.tv_title);
            h.up = (TextView) convertView.findViewById(R.id.tv_up);
            h.stat = (TextView) convertView.findViewById(R.id.tv_stat);
            h.duration = (TextView) convertView.findViewById(R.id.tv_duration);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }
        h.title.setText(v.title == null ? "" : v.title);
        String upName = v.owner != null ? v.owner.name : "";
        if (TextUtils.isEmpty(upName)) upName = "";
        h.up.setText(upName);
        h.stat.setText(ctx.getString(R.string.play_count, ToolsUtil.formatCount(v.stat.view))
                + "  " + ctx.getString(R.string.danmaku_count, ToolsUtil.formatCount(v.stat.danmaku)));
        h.duration.setText(ToolsUtil.formatDuration(v.duration));
        h.duration.setVisibility(v.duration > 0 ? View.VISIBLE : View.GONE);

        ImageLoader.load(ctx, h.cover, v.getCover(), R.drawable.bg_cover_placeholder);

        convertView.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (listener != null) listener.onClick(v);
            }
        });
        return convertView;
    }

    public interface OnItemClickListener {
        void onClick(VideoCard card);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener l) { this.listener = l; }

    static class ViewHolder {
        ImageView cover;
        TextView title;
        TextView up;
        TextView stat;
        TextView duration;
    }
}
