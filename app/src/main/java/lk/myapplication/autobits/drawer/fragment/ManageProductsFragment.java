package lk.myapplication.autobits.drawer.fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import lk.myapplication.autobits.ManageProductActivity;
import lk.myapplication.autobits.ProductRegistrationActivity;
import lk.myapplication.autobits.R;


public class ManageProductsFragment extends Fragment {



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
       View view = inflater.inflate(R.layout.fragment_manage_products, container, false);

        Button button1 = view.findViewById(R.id.btn_product_reg);
        Button button2 = view.findViewById(R.id.btn_product_mng);

        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), ProductRegistrationActivity.class);
                startActivity(intent);
            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), ManageProductActivity.class);
                startActivity(intent);
            }
        });

        return view;
    }
}