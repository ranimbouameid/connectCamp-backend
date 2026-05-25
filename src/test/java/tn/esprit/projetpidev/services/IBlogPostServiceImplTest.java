package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.*;
import tn.esprit.projetpidev.dto.blogpost.BlogPostRequest;
import tn.esprit.projetpidev.dto.blogpost.BlogPostResponse;
import tn.esprit.projetpidev.repositories.BlogPostRepository;
import tn.esprit.projetpidev.repositories.CategoryRepository;
import tn.esprit.projetpidev.repositories.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("IBlogPostServiceImpl – Unit Tests")
class IBlogPostServiceImplTest {

    @Mock private BlogPostRepository blogPostRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepo;

    @InjectMocks
    private IBlogPostServiceImpl blogPostService;

    private User user;
    private Category category;
    private BlogPost post;
    private BlogPostRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFirstName("Ali");
        user.setLastName("Ben Salah");

        category = Category.builder()
                .categoryId(10L).name("Camping").description("Desc").blogPosts(List.of()).build();

        post = BlogPost.builder()
                .postId(100L)
                .title("My First Post")
                .content("This is the content of the post.")
                .category(category)
                .user(user)
                .comments(List.of())
                .likes(List.of())
                .build();

        request = new BlogPostRequest();
        request.setTitle("My First Post");
        request.setContent("This is the content of the post.");
        request.setCategoryId(10L);
        request.setUserId(1L);
    }

    // ── createPost ────────────────────────────────────────────

    @Test
    @DisplayName("createPost – success with valid user and category")
    void createPost_success() {
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(blogPostRepository.save(any(BlogPost.class))).thenReturn(post);

        BlogPostResponse response = blogPostService.createPost(request);

        assertNotNull(response);
        assertEquals(100L, response.getPostId());
        assertEquals("My First Post", response.getTitle());
        assertEquals("Camping", response.getCategoryName());
        assertEquals(0, response.getTotalComments());
        assertEquals(0, response.getTotalLikes());
        verify(blogPostRepository).save(any(BlogPost.class));
    }

    @Test
    @DisplayName("createPost – throws when user not found")
    void createPost_userNotFound() {
        when(userRepo.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> blogPostService.createPost(request));

        assertTrue(ex.getMessage().contains("User not found"));
        verify(blogPostRepository, never()).save(any());
    }

    @Test
    @DisplayName("createPost – throws when category not found")
    void createPost_categoryNotFound() {
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> blogPostService.createPost(request));

        assertTrue(ex.getMessage().contains("Category not found"));
        verify(blogPostRepository, never()).save(any());
    }

    // ── getPostById ───────────────────────────────────────────

    @Test
    @DisplayName("getPostById – returns response for existing post")
    void getPostById_found() {
        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));

        BlogPostResponse response = blogPostService.getPostById(100L);

        assertNotNull(response);
        assertEquals("My First Post", response.getTitle());
    }

    @Test
    @DisplayName("getPostById – throws when post not found")
    void getPostById_notFound() {
        when(blogPostRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> blogPostService.getPostById(999L));

        assertTrue(ex.getMessage().contains("Post not found"));
    }

    // ── getAllPosts ───────────────────────────────────────────

    @Test
    @DisplayName("getAllPosts – returns all posts as responses")
    void getAllPosts_returnsList() {
        when(blogPostRepository.findAll()).thenReturn(List.of(post));

        List<BlogPostResponse> responses = blogPostService.getAllPosts();

        assertEquals(1, responses.size());
        assertEquals("My First Post", responses.get(0).getTitle());
    }

    // ── getPostsByUser ────────────────────────────────────────

    @Test
    @DisplayName("getPostsByUser – returns posts filtered by userId")
    void getPostsByUser_returnsList() {
        when(blogPostRepository.findByUserId(1L)).thenReturn(List.of(post));

        List<BlogPostResponse> responses = blogPostService.getPostsByUser(1L);

        assertEquals(1, responses.size());
    }

    // ── getPostsByCategory ────────────────────────────────────

    @Test
    @DisplayName("getPostsByCategory – returns posts filtered by categoryId")
    void getPostsByCategory_returnsList() {
        when(blogPostRepository.findByCategoryCategoryId(10L)).thenReturn(List.of(post));

        List<BlogPostResponse> responses = blogPostService.getPostsByCategory(10L);

        assertEquals(1, responses.size());
        assertEquals("Camping", responses.get(0).getCategoryName());
    }

    // ── searchPosts ───────────────────────────────────────────

    @Test
    @DisplayName("searchPosts – returns posts matching keyword")
    void searchPosts_returnsMatches() {
        when(blogPostRepository.findByTitleContaining("First")).thenReturn(List.of(post));

        List<BlogPostResponse> responses = blogPostService.searchPosts("First");

        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getTitle().contains("First"));
    }

    @Test
    @DisplayName("searchPosts – returns empty list when no match")
    void searchPosts_noMatch() {
        when(blogPostRepository.findByTitleContaining("xyz")).thenReturn(List.of());

        List<BlogPostResponse> responses = blogPostService.searchPosts("xyz");

        assertTrue(responses.isEmpty());
    }

    // ── updatePost ────────────────────────────────────────────

    @Test
    @DisplayName("updatePost – updates title, content, and category")
    void updatePost_success() {
        BlogPostRequest updateReq = new BlogPostRequest();
        updateReq.setTitle("Updated Title");
        updateReq.setContent("Updated content here!");
        updateReq.setCategoryId(10L);
        updateReq.setUserId(1L);

        BlogPost updatedPost = BlogPost.builder()
                .postId(100L).title("Updated Title").content("Updated content here!")
                .category(category).user(user).comments(List.of()).likes(List.of()).build();

        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(blogPostRepository.save(any(BlogPost.class))).thenReturn(updatedPost);

        BlogPostResponse response = blogPostService.updatePost(100L, updateReq);

        assertEquals("Updated Title", response.getTitle());
        verify(blogPostRepository).save(any(BlogPost.class));
    }

    @Test
    @DisplayName("updatePost – throws when post not found")
    void updatePost_postNotFound() {
        when(blogPostRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> blogPostService.updatePost(999L, request));
        verify(blogPostRepository, never()).save(any());
    }

    @Test
    @DisplayName("updatePost – throws when category not found")
    void updatePost_categoryNotFound() {
        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> blogPostService.updatePost(100L, request));
        verify(blogPostRepository, never()).save(any());
    }

    // ── deletePost ────────────────────────────────────────────

    @Test
    @DisplayName("deletePost – calls repository deleteById")
    void deletePost_callsRepository() {
        doNothing().when(blogPostRepository).deleteById(100L);

        blogPostService.deletePost(100L);

        verify(blogPostRepository, times(1)).deleteById(100L);
    }

    // ── assignCategoryToPost ──────────────────────────────────

    @Test
    @DisplayName("assignCategoryToPost – assigns category and saves")
    void assignCategoryToPost_success() {
        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(blogPostRepository.save(any(BlogPost.class))).thenReturn(post);

        BlogPost result = blogPostService.assignCategoryToPost(100L, 10L);

        assertNotNull(result);
        assertEquals(category, result.getCategory());
    }

    @Test
    @DisplayName("assignCategoryToPost – returns null when post not found")
    void assignCategoryToPost_postNull() {
        when(blogPostRepository.findById(999L)).thenReturn(Optional.empty());
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));

        BlogPost result = blogPostService.assignCategoryToPost(999L, 10L);

        assertNull(result);
        verify(blogPostRepository, never()).save(any());
    }

    @Test
    @DisplayName("assignCategoryToPost – returns null when category not found")
    void assignCategoryToPost_categoryNull() {
        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        BlogPost result = blogPostService.assignCategoryToPost(100L, 99L);

        assertNull(result);
        verify(blogPostRepository, never()).save(any());
    }

    // ── removeCategoryFromPost ────────────────────────────────

    @Test
    @DisplayName("removeCategoryFromPost – sets category to null and saves")
    void removeCategoryFromPost_success() {
        when(blogPostRepository.findById(100L)).thenReturn(Optional.of(post));
        when(blogPostRepository.save(any(BlogPost.class))).thenAnswer(i -> i.getArgument(0));

        BlogPost result = blogPostService.removeCategoryFromPost(100L);

        assertNotNull(result);
        assertNull(result.getCategory());
        verify(blogPostRepository).save(any(BlogPost.class));
    }

    @Test
    @DisplayName("removeCategoryFromPost – returns null when post not found")
    void removeCategoryFromPost_postNull() {
        when(blogPostRepository.findById(999L)).thenReturn(Optional.empty());

        BlogPost result = blogPostService.removeCategoryFromPost(999L);

        assertNull(result);
        verify(blogPostRepository, never()).save(any());
    }

    // ── mapToResponse – null collections branch ───────────────

    @Test
    @DisplayName("mapToResponse – handles null comments and likes lists")
    void mapToResponse_nullCollections() {
        BlogPost postNullCollections = BlogPost.builder()
                .postId(200L).title("T").content("C")
                .category(category).user(user)
                .comments(null).likes(null).build();

        when(blogPostRepository.findAll()).thenReturn(List.of(postNullCollections));

        List<BlogPostResponse> responses = blogPostService.getAllPosts();

        assertEquals(0, responses.get(0).getTotalComments());
        assertEquals(0, responses.get(0).getTotalLikes());
    }
}