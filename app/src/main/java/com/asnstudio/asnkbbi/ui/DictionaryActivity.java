package com.asnstudio.asnkbbi.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.database.DataSetObserver;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.asnstudio.asnkbbi.R;
import com.asnstudio.asnkbbi.data.Dictionary;
import com.asnstudio.asnkbbi.data.Word;
import com.asnstudio.asnkbbi.util.ResultFormatter;
import com.asnstudio.asnkbbi.util.Speaker;

import java.util.List;
import java.util.Locale;

public class DictionaryActivity extends AppCompatActivity
        implements AdapterView.OnItemClickListener, Dictionary.SearchResultListener,
        Dictionary.LoadListener, WordAdapter.OnSpeakListener {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private static final int EXPAND_DURATION_MS = 250;

    private boolean mAnimating = false;
    private Dictionary mDictionary;
    private WordAdapter mWAdapter;
    private Speaker mSpeaker;

    private TextView mMsgText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dictionary);

        mSpeaker = new Speaker(this);

        mMsgText = findViewById(R.id.text_msg);

        mDictionary = Dictionary.getInstance(this);

        mWAdapter = new WordAdapter(this, R.layout.item_word, this);
        mDictionary.addSearchResultListener(mWAdapter);
        mDictionary.addSearchResultListener(this);
        mDictionary.setLoadListener(this);

        final ListView lv = findViewById(R.id.list_result);
        lv.setAdapter(mWAdapter);
        lv.setOnItemClickListener(this);

        mWAdapter.registerDataSetObserver(new DataSetObserver() {
            @Override
            public void onChanged() {
                lv.setVisibility(mWAdapter.isEmpty() ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onInvalidated() {
                lv.setVisibility(View.GONE);
            }
        });

        final EditText keywordText = findViewById(R.id.edit_search_keyword);
        final View clearKeywordBtn = findViewById(R.id.clearKeywordButton);
        keywordText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mDictionary.search(s.toString().trim());
                clearKeywordBtn.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                lv.setSelection(0);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        keywordText.requestFocus();
        keywordText.post(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(keywordText, InputMethodManager.SHOW_IMPLICIT);
            }
        });

        clearKeywordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                keywordText.setText("");
            }
        });
    }

    @Override
    public void onLoading() {
        mMsgText.setText(R.string.preparing);
        mMsgText.setVisibility(View.VISIBLE);
    }

    @Override
    public void onLoadFailed() {
        mMsgText.setText(R.string.db_error);
        mMsgText.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        mDictionary.setLoadListener(null);
        mDictionary.removeSearchResultListener(mWAdapter);
        mDictionary.removeSearchResultListener(this);
        mSpeaker.close();

        if (isFinishing()) mDictionary.close();
    }

    @Override
    public void onFound(List<Word> results) {
        mMsgText.setVisibility(View.GONE);
    }

    @Override
    public void onNotFound(String keyword) {
        mMsgText.setText(getString(R.string.not_found, keyword));
        mMsgText.setVisibility(View.VISIBLE);
    }

    @Override
    public void onSpeak(Word word) {
        mSpeaker.speak(word.getWord(), LOCALE_ID);
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
        final Word w = mWAdapter.getWord(i);
        if (w == null || !w.hasMore() || mAnimating) return;

        final TextView body = view.findViewById(R.id.text_item_body);
        if (body == null || body.getWidth() == 0) {
            w.toggleExpanded();
            mWAdapter.notifyDataSetChanged();
            return;
        }

        final boolean expanding = !w.isExpanded();
        final CharSequence collapsedText = ResultFormatter.format(this, w.getText(false));
        final CharSequence expandedText = ResultFormatter.format(this, w.getText(true));
        final int width = body.getWidth();

        final int startHeight = body.getHeight();
        body.setText(expanding ? expandedText : collapsedText);
        final int endHeight = measureHeight(body, width);

        body.setText(expandedText);
        final ViewGroup.LayoutParams lp = body.getLayoutParams();
        lp.height = startHeight;
        body.setLayoutParams(lp);

        mAnimating = true;
        ValueAnimator anim = ValueAnimator.ofInt(startHeight, endHeight);
        anim.setDuration(EXPAND_DURATION_MS);
        anim.setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.asn_ease_standard));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                lp.height = (Integer) a.getAnimatedValue();
                body.setLayoutParams(lp);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() {
            private boolean done = false;

            private void finish() {
                if (done) return;
                done = true;
                body.setText(expanding ? expandedText : collapsedText);
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                body.setLayoutParams(lp);
                if (expanding != w.isExpanded()) w.toggleExpanded();
                mAnimating = false;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                finish();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                finish();
            }
        });
        anim.start();
    }

    private static int measureHeight(TextView tv, int width) {
        tv.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return tv.getMeasuredHeight();
    }
}
