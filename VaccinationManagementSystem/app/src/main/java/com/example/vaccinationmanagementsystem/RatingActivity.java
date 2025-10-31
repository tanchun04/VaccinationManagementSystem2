package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RatingActivity extends AppCompatActivity {

    private LinearLayout layoutRatingList;
    private Button btnSubmitRating;
    private RatingBar ratingBar;
    private EditText etRatingComment;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Rating> ratingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        initViews();
        loadRatings();
        setupClickListeners();
    }

    private void initViews() {
        layoutRatingList = findViewById(R.id.layoutRatingList);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);
        ratingBar = findViewById(R.id.ratingBar);
        etRatingComment = findViewById(R.id.etRatingComment);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        ratingList = new ArrayList<>();
    }

    private void loadRatings() {
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Tạo danh sách đánh giá mẫu
                createSampleRatings();
                displayRatings();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải đánh giá: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createSampleRatings() {
        ratingList.clear();
        
        // Sample ratings
        ratingList.add(new Rating("Nguyễn Văn A", 5.0f, "Dịch vụ rất tốt, nhân viên nhiệt tình", "2024-01-15"));
        ratingList.add(new Rating("Trần Thị B", 4.0f, "Quy trình nhanh gọn, sạch sẽ", "2024-01-14"));
        ratingList.add(new Rating("Lê Văn C", 5.0f, "Bác sĩ tư vấn rất chi tiết", "2024-01-13"));
        ratingList.add(new Rating("Phạm Thị D", 3.0f, "Tốt nhưng chờ hơi lâu", "2024-01-12"));
        ratingList.add(new Rating("Hoàng Văn E", 4.0f, "Cơ sở vật chất hiện đại", "2024-01-11"));
    }

    private void displayRatings() {
        layoutRatingList.removeAllViews();
        
        // Calculate average rating
        float totalRating = 0;
        for (Rating rating : ratingList) {
            totalRating += rating.getRating();
        }
        float averageRating = ratingList.isEmpty() ? 0 : totalRating / ratingList.size();
        
        // Show average rating
        View averageView = createAverageRatingView(averageRating, ratingList.size());
        layoutRatingList.addView(averageView);
        
        // Show individual ratings
        for (Rating rating : ratingList) {
            View ratingView = createRatingView(rating);
            layoutRatingList.addView(ratingView);
        }
    }

    private View createAverageRatingView(float averageRating, int totalRatings) {
        View view = getLayoutInflater().inflate(R.layout.item_average_rating, null);
        
        TextView tvAverageRating = view.findViewById(R.id.tvAverageRating);
        TextView tvTotalRatings = view.findViewById(R.id.tvTotalRatings);
        RatingBar ratingBarAverage = view.findViewById(R.id.ratingBarAverage);
        
        tvAverageRating.setText(String.format("%.1f", averageRating));
        tvTotalRatings.setText("(" + totalRatings + " đánh giá)");
        ratingBarAverage.setRating(averageRating);
        
        return view;
    }

    private View createRatingView(Rating rating) {
        View view = getLayoutInflater().inflate(R.layout.item_rating, null);
        
        TextView tvUserName = view.findViewById(R.id.tvUserName);
        TextView tvRatingComment = view.findViewById(R.id.tvRatingComment);
        TextView tvRatingDate = view.findViewById(R.id.tvRatingDate);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        
        tvUserName.setText("👤 " + rating.getUserName());
        tvRatingComment.setText(rating.getComment());
        tvRatingDate.setText("📅 " + rating.getDate());
        ratingBar.setRating(rating.getRating());
        
        return view;
    }

    private void setupClickListeners() {
        btnSubmitRating.setOnClickListener(v -> submitRating());
    }

    private void submitRating() {
        float rating = ratingBar.getRating();
        String comment = etRatingComment.getText().toString().trim();
        
        if (rating == 0) {
            Toast.makeText(this, "Vui lòng chọn điểm đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (comment.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập nhận xét", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                // Create new rating
                Rating newRating = new Rating(
                    currentUser.getFullName(),
                    rating,
                    comment,
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date())
                );
                
                ratingList.add(0, newRating); // Add to top
                displayRatings();
                
                // Clear form
                ratingBar.setRating(0);
                etRatingComment.setText("");
                
                Toast.makeText(this, "✅ Cảm ơn bạn đã đánh giá!\nĐánh giá của bạn đã được gửi thành công", 
                    Toast.LENGTH_LONG).show();
                
                // Add notification
                Notification notification = new Notification();
                notification.setUserId(currentUser.getId());
                notification.setTitle("Đánh giá dịch vụ");
                notification.setMessage("Cảm ơn bạn đã đánh giá dịch vụ. Chúng tôi sẽ cải thiện dựa trên phản hồi của bạn.");
                notification.setType("rating");
                notification.setRead(false);
                notification.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", 
                    Locale.getDefault()).format(new Date()));
                databaseHelper.addNotification(notification);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi gửi đánh giá: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Inner class for Rating
    public static class Rating {
        private String userName;
        private float rating;
        private String comment;
        private String date;

        public Rating(String userName, float rating, String comment, String date) {
            this.userName = userName;
            this.rating = rating;
            this.comment = comment;
            this.date = date;
        }

        // Getters
        public String getUserName() { return userName; }
        public float getRating() { return rating; }
        public String getComment() { return comment; }
        public String getDate() { return date; }
    }
}