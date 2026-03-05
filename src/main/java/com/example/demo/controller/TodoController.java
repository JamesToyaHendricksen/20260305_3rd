package com.example.demo.controller;

import com.example.demo.model.Todo;
import com.example.demo.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/todo")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("todos", todoService.findAll());
        return "todo/list";
    }

    @GetMapping("/new")
    public String newForm() {
        return "todo/form";
    }

    @PostMapping("/confirm")
    public String confirm(@RequestParam("title") String title, Model model, RedirectAttributes redirectAttributes) {
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "タイトルを入力してください");
            redirectAttributes.addFlashAttribute("alertType", "warning");
            return "redirect:/todo/new";
        }
        model.addAttribute("title", title.trim());
        return "todo/confirm";
    }

    @PostMapping("/complete")
    public String complete(@RequestParam("title") String title, Model model) {
        Todo todo = Todo.builder().title(title.trim()).completed(false).build();
        todoService.create(todo);
        model.addAttribute("title", todo.getTitle());
        return "todo/complete";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return todoService.findById(id)
                .map(todo -> {
                    model.addAttribute("todo", todo);
                    return "todo/edit";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("message", "対象のToDoが見つかりません");
                    redirectAttributes.addFlashAttribute("alertType", "warning");
                    return "redirect:/todo";
                });
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam("title") String title,
                         RedirectAttributes redirectAttributes) {
        return todoService.findById(id)
                .map(todo -> {
                    todo.setTitle(title.trim());
                    if (todoService.update(todo)) {
                        redirectAttributes.addFlashAttribute("message", "更新が完了しました");
                        redirectAttributes.addFlashAttribute("alertType", "success");
                    } else {
                        redirectAttributes.addFlashAttribute("message", "更新に失敗しました");
                        redirectAttributes.addFlashAttribute("alertType", "danger");
                    }
                    return "redirect:/todo";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("message", "対象のToDoが見つかりません");
                    redirectAttributes.addFlashAttribute("alertType", "warning");
                    return "redirect:/todo";
                });
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (todoService.deleteById(id)) {
            redirectAttributes.addFlashAttribute("message", "ToDoを削除しました");
            redirectAttributes.addFlashAttribute("alertType", "success");
        } else {
            redirectAttributes.addFlashAttribute("message", "削除に失敗しました");
            redirectAttributes.addFlashAttribute("alertType", "danger");
        }
        return "redirect:/todo";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!todoService.toggleCompleted(id)) {
            redirectAttributes.addFlashAttribute("message", "更新に失敗しました");
            redirectAttributes.addFlashAttribute("alertType", "danger");
        }
        return "redirect:/todo";
    }
}
