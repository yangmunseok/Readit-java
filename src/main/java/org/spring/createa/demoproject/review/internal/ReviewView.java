package org.spring.createa.demoproject.review.internal;

/**
 * 화면에 보여줄 리뷰.
 *
 * @param liked 보고 있는 사용자가 좋아요를 눌렀는지
 * @param mine  보고 있는 사용자가 쓴 리뷰인지
 */
record ReviewView(int id, String isbn13, String content, int score, int likes,
                          String commenterName, boolean liked, boolean mine) {

}
