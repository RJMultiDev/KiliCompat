package rj.kilicompat.activity.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.activity.video.info.VideoInfoActivity;
import rj.kilicompat.adapter.VideoCardAdapter;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.util.MsgUtil;
import rj.kilicompat.util.SharedPreferencesUtil;

public class SearchActivity extends BaseActivity {

    private static final String KEY_HISTORY = "search_history";
    private EditText etInput;
    private ListView lvResults;
    private ListView lvHistory;
    private View historyContainer;
    private View resultContainer;
    private VideoCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bindViews();
        setupSearchInput();
        setupHistory();
        setupClearHistory();
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_search;
    }

    private void bindViews() {
        etInput = (EditText) findViewById(R.id.et_search_input);
        lvResults = (ListView) findViewById(R.id.lv_results);
        lvHistory = (ListView) findViewById(R.id.lv_history);
        historyContainer = findViewById(R.id.history_container);
        resultContainer = findViewById(R.id.lv_results);
    }

    private void setupSearchInput() {
        etInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String q = etInput.getText().toString().trim();
                    if (!TextUtils.isEmpty(q)) doSearch(q);
                    return true;
                }
                return false;
            }
        });
    }

    private void setupHistory() {
        refreshHistory();
    }

    private void setupClearHistory() {
        View btnClear = findViewById(R.id.btn_clear_history);
        if (btnClear != null) {
            btnClear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SharedPreferencesUtil.putStringArray(SearchActivity.this, KEY_HISTORY, new String[0]);
                    refreshHistory();
                }
            });
        }
    }

    private void refreshHistory() {
        String[] arr = SharedPreferencesUtil.getStringArray(this, KEY_HISTORY);
        if (arr == null) arr = new String[0];
        ArrayAdapter<String> adp = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, arr);
        lvHistory.setAdapter(adp);
        lvHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                String q = (String) p.getItemAtPosition(pos);
                etInput.setText(q);
                doSearch(q);
            }
        });
    }

    private void pushHistory(String q) {
        String[] arr = SharedPreferencesUtil.getStringArray(this, KEY_HISTORY);
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        set.add(q);
        for (String s : arr) if (!s.equals(q)) set.add(s);
        java.util.List<String> list = new java.util.ArrayList<>(set);
        if (list.size() > 10) list = list.subList(0, 10);
        String[] out = list.toArray(new String[0]);
        SharedPreferencesUtil.putStringArray(this, KEY_HISTORY, out);
    }

    private void doSearch(final String q) {
        historyContainer.setVisibility(View.GONE);
        resultContainer.setVisibility(View.VISIBLE);
        showLoading();
        runAsync(new AsyncJob() {
            @Override
            public Object run() throws Exception {
                return KiliCompatApp.searchApi.searchVideos(q, 1);
            }

            @Override
            public void onSuccess(Object result) {
                ApiResult<rj.kilicompat.api.SearchApi.SearchResult> r =
                        (ApiResult<rj.kilicompat.api.SearchApi.SearchResult>) result;
                hideLoading();
                if (!r.isSuccess() || r.data == null) {
                    MsgUtil.toast(SearchActivity.this, r.message);
                    return;
                }
                List<VideoCard> list = r.data.videoList;
                if (list == null) list = java.util.Collections.emptyList();
                if (adapter == null) {
                    adapter = new VideoCardAdapter(SearchActivity.this);
                    lvResults.setAdapter(adapter);
                    lvResults.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                            VideoCard c = (VideoCard) adapter.getItem(pos);
                            if (c == null) return;
                            Intent i = new Intent(SearchActivity.this, VideoInfoActivity.class);
                            i.putExtra("aid", c.aid);
                            i.putExtra("bvid", c.bvid);
                            startActivity(i);
                        }
                    });
                }
                adapter.setData(list);
                if (list.isEmpty()) MsgUtil.toast(SearchActivity.this, "无结果");
                pushHistory(q);
            }

            @Override
            public void onError(Throwable t) {
                hideLoading();
                MsgUtil.toast(SearchActivity.this, t.getMessage());
            }
        });
    }

    @Override
    protected void loadOnStart() {
        /* search is user-triggered, nothing to auto-load */
    }
}
