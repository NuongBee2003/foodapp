package com.example.foodapp.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.foodapp.R;
import com.example.foodapp.databinding.ActivityShowDetailBinding;
import com.example.foodapp.manager.CartManager;
import com.example.foodapp.model.Cart;
import com.example.foodapp.model.MealDetail;
import com.example.foodapp.retrofit.ResponseMealDetail;
import com.example.foodapp.untils.Utils;
import com.example.foodapp.viewModel.ShowDetailViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

import io.paperdb.Paper;

public class ShowDetailActivity extends AppCompatActivity {

    ShowDetailViewModel viewModel;

    ActivityShowDetailBinding binding;
    int amount =0;
    Intent intent;
    String userid;

    MealDetail mealDetail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this,R.layout.activity_show_detail);
        Paper.init(this);
        intent = getIntent();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        userid = user.getUid();
        int id = getIntent().getIntExtra("idmeals",0);
        getData(id);
        eventClick();
        showData(id);
    }

    private void showData(int id) {
        List<Cart> cartList = CartManager.getInstance().getCart(userid);
        if (cartList != null) {
            boolean found = false;
            for (Cart c : cartList) {
                if (c.getMealDetail().getId() == id) {
                    binding.tvCount.setText(c.getAmount() + "");
                    amount = c.getAmount();
                    found = true;
                    break;
                }
            }
            if (!found) {
                binding.tvCount.setText(amount + "");
            }
        } else {
            binding.tvCount.setText(amount + "");
        }
    }

    private void eventClick() {
        binding.imgUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                amount = Integer.parseInt(binding.tvCount.getText().toString()) +1;
                binding.tvCount.setText(amount+"");
            }
        });
        binding.imgDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(Integer.parseInt(binding.tvCount.getText().toString()) > 0){
                    amount = Integer.parseInt(binding.tvCount.getText().toString()) - 1;
                    binding.tvCount.setText(amount+"");
                }
            }
        });
        binding.btnAddtocard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addToCard(amount);
            }
        });
    }

    private void addToCard(int amount) {
        // Ensure amount is up to date from UI if 0 passed, though 'amount' var should track it.
        // The original logic re-read from textview in the 'else' branch.
        if (amount == 0) {
             try {
                 amount = Integer.parseInt(binding.tvCount.getText().toString());
             } catch (NumberFormatException e) {
                 amount = 0;
             }
        }

        if(amount == 0){
            Toast.makeText(this,"Please choose amount",Toast.LENGTH_SHORT).show();
            return;
        }

        CartManager.getInstance().addToCart(userid, mealDetail, amount);

        Toast.makeText(this,"Add to card success",Toast.LENGTH_SHORT).show();
        setResult(Activity.RESULT_OK,intent);
        finish();
    }

    private void getData(int id) {
        viewModel = new ViewModelProvider(this).get(ShowDetailViewModel.class);
        viewModel.detailMutableLiveData(id).observe(this, new Observer<ResponseMealDetail>() {
            @Override
            public void onChanged(ResponseMealDetail responseMealDetail) {
                if(responseMealDetail.isSuccess()){
                    mealDetail = responseMealDetail.getResult().get(0);
                    binding.tvName.setText(mealDetail.getMeal());
                    binding.tvDesp.setText(mealDetail.getInstructions());
                    binding.tvGiatien.setText("$"+mealDetail.getPrice());
                    Glide.with(ShowDetailActivity.this).load(mealDetail.getStrmealthumb()).into(binding.imgMeal);
                }
            }
        });
    }
}