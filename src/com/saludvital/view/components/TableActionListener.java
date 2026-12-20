package com.saludvital.view.components;

// Listener clásico para recibir clics de botones embebidos en celdas de JTable
public interface TableActionListener {

    void onAction(int row, int column, Object currentValue);
}
