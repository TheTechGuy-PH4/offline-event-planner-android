package com.motherland.eventplanner;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public final class MainActivity extends AppCompatActivity {
  private static final int INK = Color.rgb(27, 61, 63), TEAL = Color.rgb(23, 105, 107);
  private static final int MUTED = Color.rgb(92, 113, 107), LINE = Color.rgb(217, 228, 220);
  private static final int PAPER = Color.rgb(245, 247, 243), GOLD = Color.rgb(249, 235, 205);
  private PlannerViewModel model;
  private LinearLayout root;
  private FrameLayout body;
  private final DateTimeFormatter readable =
      DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault());

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    model = new ViewModelProvider(this).get(PlannerViewModel.class);
    root = column(0);
    root.setFocusableInTouchMode(true);
    root.setBackgroundColor(PAPER);
    setContentView(root);
    ViewCompat.setOnApplyWindowInsetsListener(
        root,
        (view, insets) -> {
          Insets bars =
              insets.getInsets(
                  WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
          Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
          view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
          return insets;
        });
    getOnBackPressedDispatcher()
        .addCallback(
            this,
            new OnBackPressedCallback(true) {
              @Override
              public void handleOnBackPressed() {
                if (model.busy) return;
                if (model.screen == PlannerViewModel.Screen.EDITOR) cancelEditor();
                else if (model.screen == PlannerViewModel.Screen.REGISTER)
                  model.navigate(PlannerViewModel.Screen.LOGIN);
                else if (model.screen == PlannerViewModel.Screen.CALENDAR)
                  model.navigate(PlannerViewModel.Screen.EVENTS);
                else finish();
              }
            });
    model.changes().observe(this, ignored -> render());
  }

  private void render() {
    // Clear focus from the outgoing screen before removing its views, avoiding stale IME panning.
    root.requestFocus();
    root.removeAllViews();
    if (model.user() == null && model.screen != PlannerViewModel.Screen.REGISTER)
      model.screen = PlannerViewModel.Screen.LOGIN;
    header();
    body = new FrameLayout(this);
    root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
    if (model.user() == null) {
      auth();
      return;
    }
    switch (model.screen) {
      case CALENDAR:
        calendar();
        break;
      case EDITOR:
        editor();
        break;
      default:
        events();
        break;
    }
  }

  private void header() {
    LinearLayout header = row();
    header.setPadding(dp(16), dp(12), dp(12), dp(12));
    header.setGravity(Gravity.CENTER_VERTICAL);
    header.setBackgroundColor(Color.WHITE);
    ImageView icon = new ImageView(this);
    icon.setImageResource(R.drawable.ic_planner);
    icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    header.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));
    LinearLayout brand = column(0);
    brand.setPadding(dp(10), 0, dp(4), 0);
    TextView name = text(getString(R.string.app_name), 17, INK);
    name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    brand.addView(name);
    TextView caption = text(getString(R.string.brand_caption), 9, MUTED);
    caption.setLetterSpacing(.10f);
    brand.addView(caption);
    header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
    if (model.user() != null) {
      MaterialButton logout =
          button(R.string.sign_out, R.id.sign_out, false, view -> model.logout());
      logout.setTextSize(12);
      logout.setMinWidth(0);
      logout.setPadding(dp(8), 0, dp(8), 0);
      header.addView(logout, new LinearLayout.LayoutParams(-2, dp(48)));
    }
    root.addView(header);
    if (model.user() != null && model.screen != PlannerViewModel.Screen.EDITOR) {
      LinearLayout tabs = row();
      tabs.setPadding(dp(18), dp(8), dp(18), dp(8));
      MaterialButton events =
          button(
              R.string.events_tab,
              R.id.events_tab,
              model.screen == PlannerViewModel.Screen.EVENTS,
              view -> model.navigate(PlannerViewModel.Screen.EVENTS));
      MaterialButton calendar =
          button(
              R.string.calendar_tab,
              R.id.calendar_tab,
              model.screen == PlannerViewModel.Screen.CALENDAR,
              view -> model.navigate(PlannerViewModel.Screen.CALENDAR));
      tabs.addView(events, weighted());
      tabs.addView(calendar, weighted());
      root.addView(tabs);
    }
  }

  private void auth() {
    boolean register = model.screen == PlannerViewModel.Screen.REGISTER;
    LinearLayout page = scrollPage();
    gap(page, 18);
    headline(page, getString(R.string.auth_headline), 30);
    paragraph(page, R.string.auth_intro);
    gap(page, 16);
    LinearLayout card = panel();
    page.addView(card);
    headline(card, getString(register ? R.string.register : R.string.sign_in), 23);
    gap(card, 12);
    EditText username =
        field(
            card,
            R.string.username,
            R.string.username_hint,
            R.id.username,
            model.usernameDraft,
            false,
            false,
            32);
    username.setInputType(
        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
    username.setAutofillHints(View.AUTOFILL_HINT_USERNAME);
    watch(username, value -> model.usernameDraft = value);
    EditText password =
        field(card, R.string.password, R.string.password_hint, R.id.password, "", true, false, 128);
    password.setAutofillHints(register ? "newPassword" : View.AUTOFILL_HINT_PASSWORD);
    EditText confirmation =
        register
            ? field(
                card,
                R.string.repeat_password,
                R.string.password_hint,
                R.id.confirm_password,
                "",
                true,
                false,
                128)
            : null;
    status(card);
    MaterialButton submit =
        button(
            register ? R.string.register : R.string.sign_in,
            R.id.auth_primary,
            true,
            view ->
                model.authenticate(
                    username.getText().toString(),
                    password.getText().toString(),
                    confirmation == null ? "" : confirmation.getText().toString(),
                    register));
    if (model.busy) submit.setText(R.string.working);
    card.addView(submit, full());
    MaterialButton change =
        button(
            register ? R.string.switch_login : R.string.switch_register,
            R.id.auth_switch,
            false,
            view ->
                model.navigate(
                    register ? PlannerViewModel.Screen.LOGIN : PlannerViewModel.Screen.REGISTER));
    page.addView(change, full());
    gap(page, 16);
    paragraph(page, R.string.auth_note);
  }

  private void events() {
    LinearLayout page = column(18);
    body.addView(page, new FrameLayout.LayoutParams(-1, -1));
    TextView account = text(getString(R.string.account_name, model.user().username), 12, MUTED);
    page.addView(account);
    gap(page, 10);
    headline(page, getString(R.string.events_headline), 29);
    paragraph(page, R.string.events_intro);
    TextView count =
        text(
            getResources()
                .getQuantityString(R.plurals.event_count, model.events.size(), model.events.size()),
            13,
            TEAL);
    count.setId(R.id.event_count);
    page.addView(count);
    status(page);
    page.addView(
        button(R.string.add_event, R.id.add_event, true, view -> model.newEvent()), full());
    gap(page, 12);
    if (model.busy && model.events.isEmpty())
      page.addView(text(getString(R.string.loading), 14, MUTED));
    else if (model.events.isEmpty()) empty(page, false);
    else {
      RecyclerView grid = grid(model.events);
      page.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));
    }
  }

  private void calendar() {
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    body.addView(scroll);
    LinearLayout page = column(16);
    scroll.addView(page);
    paragraph(page, R.string.calendar_intro);
    LinearLayout navigation = row();
    navigation.setGravity(Gravity.CENTER_VERTICAL);
    MaterialButton previous =
        button(R.string.previous_symbol, R.id.previous_month, false, view -> model.moveMonth(-1));
    previous.setContentDescription(getString(R.string.previous_month));
    previous.setMinWidth(0);
    MaterialButton next =
        button(R.string.next_symbol, R.id.next_month, false, view -> model.moveMonth(1));
    next.setContentDescription(getString(R.string.next_month));
    next.setMinWidth(0);
    TextView month =
        text(
            model.month.format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale.getDefault())),
            22,
            INK);
    month.setTypeface(Typeface.SERIF);
    month.setGravity(Gravity.CENTER);
    month.setId(R.id.month_label);
    navigation.addView(previous, new LinearLayout.LayoutParams(dp(48), dp(48)));
    navigation.addView(month, new LinearLayout.LayoutParams(0, -2, 1));
    navigation.addView(next, new LinearLayout.LayoutParams(dp(48), dp(48)));
    page.addView(navigation);
    LinearLayout week = row();
    for (String day : getResources().getStringArray(R.array.weekdays)) {
      TextView label = text(day, 11, MUTED);
      label.setGravity(Gravity.CENTER);
      week.addView(label, weighted());
    }
    page.addView(week);
    gap(page, 10);
    Map<LocalDate, Integer> counts = new HashMap<>();
    for (EventRecord event : model.events) counts.merge(event.date, 1, Integer::sum);
    LinearLayout monthGrid = column(0);
    monthGrid.setId(R.id.calendar_grid);
    page.addView(monthGrid);
    List<LocalDate> dates = CalendarMonth.cells(model.month);
    for (int row = 0; row < 6; row++) {
      LinearLayout line = row();
      // Dates with event counts span two lines; baseline alignment would clip their cells.
      line.setBaselineAligned(false);
      monthGrid.addView(line);
      for (int col = 0; col < 7; col++) {
        LocalDate date = dates.get(row * 7 + col);
        if (date == null) {
          line.addView(new View(this), new LinearLayout.LayoutParams(0, dp(53), 1));
          continue;
        }
        int count = counts.getOrDefault(date, 0);
        TextView cell =
            text(
                count == 0
                    ? String.valueOf(date.getDayOfMonth())
                    : getString(R.string.day_count, date.getDayOfMonth(), count),
                14,
                INK);
        cell.setGravity(Gravity.CENTER);
        cell.setTag(date.toString());
        cell.setContentDescription(
            getResources()
                .getQuantityString(
                    R.plurals.calendar_day_accessibility, count, date.format(readable), count));
        cell.setBackground(shape(date.equals(model.selectedDate) ? GOLD : Color.WHITE, LINE, 8));
        cell.setOnClickListener(
            view -> {
              if (!model.busy) model.selectDate(date);
            });
        cell.setFocusable(true);
        cell.setEnabled(!model.busy);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(51), 1);
        params.setMargins(dp(1), dp(1), dp(1), dp(1));
        line.addView(cell, params);
      }
    }
    gap(page, 18);
    TextView day = text(model.selectedDate.format(readable), 20, INK);
    day.setId(R.id.selected_date);
    day.setTypeface(Typeface.SERIF);
    page.addView(day);
    List<EventRecord> selected = new ArrayList<>();
    for (EventRecord event : model.events)
      if (event.date.equals(model.selectedDate)) selected.add(event);
    status(page);
    page.addView(
        button(R.string.add_event, R.id.add_event, true, view -> model.newEvent()), full());
    gap(page, 10);
    if (selected.isEmpty()) empty(page, true);
    else
      for (EventRecord event : selected) {
        page.addView(eventCard(event), full());
        gap(page, 8);
      }
  }

  private void editor() {
    LinearLayout page = scrollPage();
    headline(page, getString(model.editingId == 0 ? R.string.new_event : R.string.edit_event), 30);
    paragraph(page, R.string.editor_intro);
    gap(page, 8);
    EditText title =
        field(
            page,
            R.string.event_title,
            R.string.event_title_hint,
            R.id.event_title,
            model.titleDraft,
            false,
            false,
            80);
    watch(title, value -> model.titleDraft = value);
    label(page, R.string.event_date, R.id.event_date);
    MaterialButton date = button(0, R.id.event_date, false, view -> chooseDate());
    date.setText(model.dateDraft.format(readable));
    date.setContentDescription(getString(R.string.event_date));
    page.addView(date, full());
    gap(page, 12);
    EditText notes =
        field(
            page,
            R.string.event_notes,
            R.string.event_notes_hint,
            R.id.event_notes,
            model.notesDraft,
            false,
            true,
            2000);
    watch(notes, value -> model.notesDraft = value);
    status(page);
    MaterialButton save = button(R.string.save_event, R.id.save_event, true, view -> model.save());
    if (model.busy) save.setText(R.string.working);
    page.addView(save, full());
    page.addView(
        button(R.string.cancel, R.id.cancel_editor, false, view -> cancelEditor()), full());
    if (model.editingId != 0) {
      MaterialButton delete =
          button(
              R.string.delete_event,
              R.id.delete_event,
              false,
              view ->
                  new AlertDialog.Builder(this)
                      .setTitle(R.string.delete_heading)
                      .setMessage(R.string.delete_message)
                      .setNegativeButton(R.string.cancel, null)
                      .setPositiveButton(R.string.delete_confirm, (dialog, which) -> model.delete())
                      .show());
      delete.setTextColor(Color.rgb(151, 61, 43));
      page.addView(delete, full());
    }
  }

  private void chooseDate() {
    LocalDate current = model.dateDraft;
    DatePickerDialog picker =
        new DatePickerDialog(
            this,
            (view, year, month, day) -> {
              model.dateDraft = LocalDate.of(year, month + 1, day);
              MaterialButton button = findViewById(R.id.event_date);
              button.setText(model.dateDraft.format(readable));
            },
            current.getYear(),
            current.getMonthValue() - 1,
            current.getDayOfMonth());
    picker
        .getDatePicker()
        .setMinDate(
            LocalDate.of(1900, 1, 1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
    picker
        .getDatePicker()
        .setMaxDate(
            LocalDate.of(2100, 12, 31)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
    picker.show();
  }

  private void cancelEditor() {
    if (model.busy) return;
    if (!model.dirty()) model.cancelEditor();
    else
      new AlertDialog.Builder(this)
          .setTitle(R.string.discard_heading)
          .setMessage(R.string.discard_message)
          .setNegativeButton(R.string.keep_editing, null)
          .setPositiveButton(R.string.discard, (dialog, which) -> model.cancelEditor())
          .show();
  }

  private RecyclerView grid(List<EventRecord> events) {
    RecyclerView grid = new RecyclerView(this);
    grid.setId(R.id.event_grid);
    int width = getResources().getConfiguration().screenWidthDp;
    grid.setLayoutManager(new GridLayoutManager(this, width >= 840 ? 3 : width >= 360 ? 2 : 1));
    grid.setAdapter(
        new RecyclerView.Adapter<EventHolder>() {
          @NonNull
          @Override
          public EventHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout card = column(12);
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(-1, -2);
            params.setMargins(dp(3), dp(3), dp(7), dp(9));
            card.setLayoutParams(params);
            return new EventHolder(card);
          }

          @Override
          public void onBindViewHolder(@NonNull EventHolder holder, int position) {
            bindCard(holder.card, events.get(position));
          }

          @Override
          public int getItemCount() {
            return events.size();
          }
        });
    return grid;
  }

  private final class EventHolder extends RecyclerView.ViewHolder {
    final LinearLayout card;

    EventHolder(LinearLayout card) {
      super(card);
      this.card = card;
    }
  }

  private View eventCard(EventRecord event) {
    LinearLayout card = column(16);
    bindCard(card, event);
    return card;
  }

  private void bindCard(LinearLayout card, EventRecord event) {
    card.removeAllViews();
    card.setBackground(shape(Color.WHITE, LINE, 12));
    card.setMinimumHeight(dp(164));
    TextView date = text(event.date.format(readable), 12, TEAL);
    date.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    card.addView(date);
    gap(card, 12);
    TextView title = text(event.title, 20, INK);
    title.setTypeface(Typeface.SERIF);
    title.setMaxLines(3);
    card.addView(title);
    gap(card, 8);
    TextView notes =
        text(event.details.isEmpty() ? getString(R.string.no_notes) : event.details, 13, MUTED);
    notes.setMaxLines(3);
    card.addView(notes);
    card.setTag("event:" + event.id);
    card.setContentDescription(getString(R.string.edit_event_action, event.title));
    card.setFocusable(true);
    card.setClickable(true);
    card.setEnabled(!model.busy);
    card.setOnClickListener(view -> model.editEvent(event));
  }

  private void empty(LinearLayout page, boolean day) {
    LinearLayout panel = panel();
    gap(panel, 14);
    headline(panel, getString(day ? R.string.empty_day : R.string.empty_events), 23);
    paragraph(panel, day ? R.string.empty_day_note : R.string.empty_events_note);
    gap(panel, 14);
    page.addView(panel, full());
  }

  private void status(LinearLayout page) {
    TextView status = text(model.message, 14, INK);
    status.setId(R.id.status_message);
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    if (!model.message.isEmpty()) {
      status.setPadding(dp(12), dp(10), dp(12), dp(10));
      status.setBackground(shape(GOLD, Color.TRANSPARENT, 8));
    }
    page.addView(status, full());
  }

  private LinearLayout scrollPage() {
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    body.addView(scroll);
    LinearLayout page = column(22);
    scroll.addView(page);
    return page;
  }

  private EditText field(
      LinearLayout parent,
      int label,
      int hint,
      int id,
      String value,
      boolean password,
      boolean multiline,
      int maximum) {
    label(parent, label, id);
    EditText field = new EditText(this);
    field.setId(id);
    field.setTextSize(16);
    field.setTextColor(INK);
    field.setHintTextColor(MUTED);
    field.setHint(hint);
    field.setText(value);
    field.setPadding(dp(12), dp(12), dp(12), dp(12));
    field.setBackground(shape(Color.WHITE, LINE, 8));
    field.setMinimumHeight(dp(52));
    field.setSaveEnabled(false);
    field.setFilters(new InputFilter[] {new InputFilter.LengthFilter(maximum)});
    field.setInputType(
        InputType.TYPE_CLASS_TEXT
            | (password
                ? InputType.TYPE_TEXT_VARIATION_PASSWORD
                : multiline
                    ? InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    : InputType.TYPE_TEXT_FLAG_CAP_SENTENCES));
    if (multiline) {
      field.setMinLines(4);
      field.setGravity(Gravity.TOP | Gravity.START);
    } else field.setSingleLine(true);
    field.setEnabled(!model.busy);
    parent.addView(field, full());
    gap(parent, 14);
    return field;
  }

  private void watch(EditText field, Consumer<String> changed) {
    field.addTextChangedListener(
        new TextWatcher() {
          @Override
          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

          @Override
          public void onTextChanged(CharSequence s, int start, int before, int count) {
            changed.accept(s.toString());
          }

          @Override
          public void afterTextChanged(Editable value) {}
        });
  }

  private void label(LinearLayout parent, int resource, int target) {
    TextView label = text(getString(resource), 13, INK);
    label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    label.setLabelFor(target);
    parent.addView(label);
    gap(parent, 7);
  }

  private MaterialButton button(int text, int id, boolean primary, View.OnClickListener action) {
    MaterialButton button = new MaterialButton(this);
    if (text != 0) button.setText(text);
    button.setId(id);
    button.setAllCaps(false);
    button.setTextSize(14);
    button.setCornerRadius(dp(9));
    button.setMinHeight(dp(48));
    button.setInsetTop(0);
    button.setInsetBottom(0);
    button.setBackgroundTintList(ColorStateList.valueOf(primary ? TEAL : Color.WHITE));
    button.setTextColor(primary ? Color.WHITE : TEAL);
    button.setStrokeColor(ColorStateList.valueOf(primary ? TEAL : LINE));
    button.setStrokeWidth(dp(1));
    button.setEnabled(!model.busy);
    button.setAlpha(model.busy ? .55f : 1f);
    button.setOnClickListener(
        view -> {
          android.view.inputmethod.InputMethodManager keyboard =
              (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
          if (keyboard != null) keyboard.hideSoftInputFromWindow(root.getWindowToken(), 0);
          action.onClick(view);
        });
    return button;
  }

  private void headline(LinearLayout parent, String value, int size) {
    TextView heading = text(value, size, INK);
    heading.setTypeface(Typeface.SERIF);
    heading.setAccessibilityHeading(true);
    parent.addView(heading);
    gap(parent, 10);
  }

  private void paragraph(LinearLayout parent, int resource) {
    TextView p = text(getString(resource), 14, MUTED);
    p.setLineSpacing(dp(3), 1f);
    parent.addView(p);
    gap(parent, 16);
  }

  private LinearLayout panel() {
    LinearLayout card = column(18);
    card.setBackground(shape(Color.WHITE, LINE, 12));
    return card;
  }

  private LinearLayout column(int padding) {
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(dp(padding), dp(padding), dp(padding), dp(padding));
    return layout;
  }

  private LinearLayout row() {
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.HORIZONTAL);
    return layout;
  }

  private TextView text(String value, int size, int color) {
    TextView view = new TextView(this);
    view.setText(value);
    view.setTextSize(size);
    view.setTextColor(color);
    return view;
  }

  private GradientDrawable shape(int fill, int stroke, int radius) {
    GradientDrawable shape = new GradientDrawable();
    shape.setColor(fill);
    shape.setCornerRadius(dp(radius));
    shape.setStroke(dp(1), stroke);
    return shape;
  }

  private LinearLayout.LayoutParams full() {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.setMargins(0, dp(5), 0, dp(5));
    return p;
  }

  private LinearLayout.LayoutParams weighted() {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
    p.setMargins(dp(3), 0, dp(3), 0);
    return p;
  }

  private void gap(LinearLayout parent, int height) {
    parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
  }

  private int dp(int value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
  }
}
