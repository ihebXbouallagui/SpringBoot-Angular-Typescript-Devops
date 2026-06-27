import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { of } from 'rxjs';
import {
  BlogAdminService,
  CommentWithSentiment,
  Post,
  PostSummary,
  TrendingPost,
} from './blog.service';
import { BlogAdminComponent } from './blog-admin.component';

describe('BlogAdminComponent', () => {
  let fixture: ComponentFixture<BlogAdminComponent>;
  let component: BlogAdminComponent;
  let blogService: jasmine.SpyObj<BlogAdminService>;

  const makePostSummary = (overrides: Partial<PostSummary> = {}): PostSummary => ({
    id: 1,
    authorId: 1,
    title: 'Post title',
    content: 'Post content',
    imageUrl: null,
    createdAt: '2026-01-01T10:00:00.000Z',
    updatedAt: '2026-01-01T10:00:00.000Z',
    commentsCount: 0,
    reactionsCount: 0,
    ...overrides,
  });

  const makePost = (overrides: Partial<Post> = {}): Post => ({
    ...makePostSummary(overrides),
    comments: [],
    reactions: [],
    ...overrides,
  } as Post);

  const makeTrendingPost = (overrides: Partial<TrendingPost> = {}): TrendingPost => ({
    id: 1,
    authorId: 1,
    content: 'Trending content',
    imageUrl: null,
    createdAt: '2026-01-01T10:00:00.000Z',
    updatedAt: '2026-01-01T10:00:00.000Z',
    commentsCount: 0,
    reactionsCount: 0,
    trendingScore: 5,
    ...overrides,
  });

  beforeEach(async () => {
    blogService = jasmine.createSpyObj<BlogAdminService>('BlogAdminService', [
      'getAllPosts',
      'getTrendingPosts',
      'getAllCommentsWithSentiment',
      'createPost',
      'updatePost',
      'deletePost',
      'getPostById',
      'createComment',
      'updateComment',
      'deleteComment',
      'deleteReaction',
      'getCommentsByPost',
      'getReactionsByPost',
      'getSentimentSummary',
    ]);

    const sentimentRow: CommentWithSentiment = {
      id: 1,
      authorId: 1,
      content: 'Comment',
      createdAt: '2026-01-01T10:00:00.000Z',
      postId: 1,
      sentiment: 'POSITIVE',
      score: 0.8,
    };

    blogService.getAllPosts.and.returnValue(of([makePostSummary()]));
    blogService.getTrendingPosts.and.returnValue(of([makeTrendingPost()]));
    blogService.getAllCommentsWithSentiment.and.returnValue(of([sentimentRow]));
    blogService.createPost.and.returnValue(of(makePost({ id: 20 })));
    blogService.updatePost.and.returnValue(of(makePost({ id: 1 })));
    blogService.deletePost.and.returnValue(of(void 0));
    blogService.getPostById.and.returnValue(of(makePost()));
    blogService.createComment.and.returnValue(
      of({
        id: 10,
        authorId: 1,
        content: 'Comment',
        createdAt: '2026-01-01T10:00:00.000Z',
        updatedAt: '2026-01-01T10:00:00.000Z',
        postId: 1,
      })
    );
    blogService.updateComment.and.returnValue(
      of({
        id: 10,
        authorId: 1,
        content: 'Updated',
        createdAt: '2026-01-01T10:00:00.000Z',
        updatedAt: '2026-01-01T10:00:00.000Z',
        postId: 1,
      })
    );
    blogService.deleteComment.and.returnValue(of(void 0));
    blogService.deleteReaction.and.returnValue(of(void 0));
    blogService.getCommentsByPost.and.returnValue(of([]));
    blogService.getReactionsByPost.and.returnValue(of([]));
    blogService.getSentimentSummary.and.returnValue(
      of({
        postId: 1,
        totalComments: 1,
        positive: 1,
        negative: 0,
        neutral: 0,
        dominantSentiment: 'POSITIVE',
      })
    );

    await TestBed.configureTestingModule({
      imports: [BlogAdminComponent],
      providers: [{ provide: BlogAdminService, useValue: blogService }],
    }).compileComponents();

    fixture = TestBed.createComponent(BlogAdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and load posts/trending/sentiment on init', () => {
    expect(component).toBeTruthy();
    expect(blogService.getAllPosts).toHaveBeenCalled();
    expect(blogService.getTrendingPosts).toHaveBeenCalledWith(1000);
    expect(blogService.getAllCommentsWithSentiment).toHaveBeenCalled();
    expect(component.posts.length).toBe(1);
    expect(component.trendingPosts.length).toBe(1);
    expect(component.commentsWithSentiment.length).toBe(1);
  });

  it('should sort posts by title asc then desc', () => {
    component.posts = [
      makePostSummary({ id: 1, title: 'Beta' }),
      makePostSummary({ id: 2, title: 'Alpha' }),
    ];

    component.toggleSort('posts', 'title');
    expect(component.paginatedPosts.map((post) => post.title)).toEqual(['Alpha', 'Beta']);

    component.toggleSort('posts', 'title');
    expect(component.paginatedPosts.map((post) => post.title)).toEqual(['Beta', 'Alpha']);
  });

  it('should paginate posts with page size 10', () => {
    component.posts = Array.from({ length: 11 }, (_, i) =>
      makePostSummary({ id: i + 1, title: `Post ${i + 1}` })
    );
    component.currentPage.posts = 1;

    expect(component.postsTotalPages).toBe(2);
    expect(component.paginatedPosts.length).toBe(10);

    component.nextPage('posts');
    expect(component.currentPage.posts).toBe(2);
    expect(component.paginatedPosts.length).toBe(1);
  });

  it('should create post with image and reset modal form', fakeAsync(() => {
    component.openCreatePostModal();
    component.createPostModel.authorId = 1;
    component.createPostModel.title = '';
    component.createPostModel.content = 'New content';
    component.createPostModel.imageUrl = 'data:image/png;base64,AAAA';

    component.createPost();
    tick(650);

    expect(blogService.createPost).toHaveBeenCalledWith({
      authorId: 1,
      title: null,
      content: 'New content',
      imageUrl: 'data:image/png;base64,AAAA',
    });
    expect(component.modalCreatePost).toBeFalse();
    expect(component.createPostModel.content).toBe('');
    expect(component.createPostModel.imageUrl).toBeNull();
  }));

  it('should update post with removeImage and apply local changes', () => {
    component.posts = [makePostSummary({ id: 5, title: 'Old', content: 'Old content', imageUrl: 'data:image/png;base64,AAAA' })];
    component.selectedPost = { id: 5 } as Post;
    component.modalEditPost = true;
    component.editPostModel.title = 'Updated title';
    component.editPostModel.content = 'Updated content';
    component.editPostModel.imageUrl = null;
    component.editPostModel.removeImage = true;

    component.updatePost();

    expect(blogService.updatePost).toHaveBeenCalledWith(5, {
      title: 'Updated title',
      content: 'Updated content',
      imageUrl: null,
      removeImage: true,
    });
    expect(component.posts[0].title).toBe('Updated title');
    expect(component.posts[0].content).toBe('Updated content');
    expect(component.posts[0].imageUrl).toBeNull();
    expect(component.modalEditPost).toBeFalse();
  });
});
