package edu.cinec.assign1.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import edu.cinec.assign1.R;
import edu.cinec.assign1.models.Question;
import java.util.List;

public class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.QuestionViewHolder> {

    private List<Question> questions;
    private OnQuestionClickListener clickListener;
    private OnQuestionLongClickListener longClickListener;

    public QuestionAdapter(List<Question> bookmarkedQuestions, OnQuestionClickListener clickListener) {
        this(bookmarkedQuestions, clickListener, null);
    }

    public interface OnQuestionClickListener {
        void onQuestionClick(Question question);
        void onBookmarkClick(Question question);
    }

    public interface OnQuestionLongClickListener {
        void onQuestionLongClick(Question question);
    }

    public QuestionAdapter(List<Question> questions, OnQuestionClickListener clickListener, OnQuestionLongClickListener longClickListener) {
        this.questions = questions;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        Question question = questions.get(position);
        holder.bind(question, clickListener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    public void updateQuestions(List<Question> newQuestions) {
        this.questions = newQuestions;
        notifyDataSetChanged();
    }

    static class QuestionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvQuestion, tvCategory, tvCustomIndicator;
        private ImageButton btnBookmark, btnDelete;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvCustomIndicator = itemView.findViewById(R.id.tvCustomIndicator);
            btnBookmark = itemView.findViewById(R.id.btnBookmark);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Question question, OnQuestionClickListener clickListener, OnQuestionLongClickListener longClickListener) {
            tvQuestion.setText(question.getQuestion());
            tvCategory.setText(question.getCategory());

            // Check if it's a custom question
            boolean isCustomQuestion = question.getId().startsWith("custom_");

            // Show/hide custom indicator and delete button
            if (isCustomQuestion) {
                tvCustomIndicator.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);
            } else {
                tvCustomIndicator.setVisibility(View.GONE);
                btnDelete.setVisibility(View.GONE);
            }

            // Update bookmark icon
            if (question.isBookmarked()) {
                btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
                btnBookmark.setColorFilter(itemView.getContext().getResources().getColor(R.color.bookmark_color));
            } else {
                btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
                btnBookmark.setColorFilter(itemView.getContext().getResources().getColor(R.color.text_secondary));
            }

            // Normal click for viewing question details
            itemView.setOnClickListener(v -> clickListener.onQuestionClick(question));

            // Delete button click (only for custom questions)
            btnDelete.setOnClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onQuestionLongClick(question);
                }
            });

            // Long click for delete option (only for custom questions) - optional
            itemView.setOnLongClickListener(v -> {
                if (isCustomQuestion && longClickListener != null) {
                    longClickListener.onQuestionLongClick(question);
                    return true;
                }
                return false;
            });

            // Bookmark click
            btnBookmark.setOnClickListener(v -> clickListener.onBookmarkClick(question));
        }
    }
}