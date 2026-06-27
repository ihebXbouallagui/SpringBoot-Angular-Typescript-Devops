package tn.esprit.blogservice.service;

import tn.esprit.blogservice.dto.request.CreatePostRequest;
import tn.esprit.blogservice.dto.request.UpdatePostRequest;
import tn.esprit.blogservice.dto.response.PostResponse;
import tn.esprit.blogservice.dto.response.PostSummaryResponse;
import tn.esprit.blogservice.dto.response.TrendingPostResponse;

import java.util.List;

public interface PostService {

    PostResponse createPost(CreatePostRequest request);

    PostResponse getPostById(Long postId);

    List<PostSummaryResponse> getAllPosts();

    List<PostSummaryResponse> getPostsByAuthorId(Long authorId);

    PostResponse updatePost(Long postId, UpdatePostRequest request);

    void deletePost(Long postId);

    List<TrendingPostResponse> getTrendingPosts(int limit);
}
