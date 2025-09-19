package com.du.post1.controller;

import com.du.post1.domain.Post;
import com.du.post1.mapper.PostMapper;
import com.du.post1.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;

@Controller
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 게시글 목록
    @GetMapping("/posts")
    public String list(@RequestParam(defaultValue = "1") int page, Model model) {
        int pageSize = 10;  // 최대 가져오는 행의 개수
        int blockSize = 10;
        int totalCount = postService.count();   // 총 게시글 수
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        int offset = (page - 1) * pageSize; // 데이터를 몇 개를 건너뛸지

        model.addAttribute("posts", postService.findPage(offset, pageSize));
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        //페이지네비게이션 계산
        int currenBlock = (page - 1) / blockSize;   // 0~based 블럭 번호
        int startPage = currenBlock * pageSize + 1;
        int endPage = Math.min(startPage + pageSize - 1, totalPages);

        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("blockSize", blockSize);

        return "list";
    }

    @GetMapping("/posts/new")
    public String createForm(Model model) {
        return "form";  // /WEB-INF/jsp/form.jsp
    }

    @PostMapping("/posts")
    public String create(@RequestParam String title,
                         @RequestParam String content,
                         @RequestParam String writer) {
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setWriter(writer);
        postService.create(post);
        return "redirect:/posts";
    }

    //게시글 상세 보기
    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Post post = postService.findById(id);
        model.addAttribute("post", post);
        return "detail";
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Post post = postService.findById(id);
        model.addAttribute("post", post);
        return "form";  // form.jsp(수정용)
    }

    @PostMapping("/posts/{id}/edit")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam String content,
                         @RequestParam String writer) {
       Post post = new Post();
       post.setId(id);
       post.setTitle(title);
       post.setContent(content);
       post.setWriter(writer);
       postService.update(post);
       return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id) {
        postService.delete(id);
        return "redirect:/posts";
    }
    
//    @PostConstruct
//    public void init() {
//        for  (int i = 0; i <= 50; i++) {
//            Post post = new Post();
//            post.setTitle("테스트 제목 " + i);
//            post.setContent("이것은 테스트 내용입니다, 번호: " + i);
//            post.setWriter("작성자" + (i % 5 + 1));    // 작성자 1 ~ 작성자 5
//            postService.create(post);
//        }
//        System.out.println("테스트 게시글 생성 완료");
//    }
}
